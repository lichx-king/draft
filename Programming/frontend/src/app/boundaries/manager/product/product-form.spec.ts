import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { NgForm } from '@angular/forms';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { emptyProductForm, ProductFormModel } from '../../../models/product-form';
import { Page } from '../../../models/page';
import { ManagedProduct } from '../../../models/managed-product';
import {
  PRODUCT_CATALOG_API,
  PRODUCT_CREATE_API,
  PRODUCT_EDIT_API,
  ProductCatalogApi,
  ProductCreateApi,
  ProductEditApi,
} from '../../../services/manager-product-api.tokens';
import { Banner, NotificationService } from '../../../services/notification.service';
import { AddProductScreen } from './add-product-screen';
import { EditProductScreen } from './edit-product-screen';
import { ManageProductScreen } from './manage-product-screen';
import { ProductFormComponent } from './product-form';

function validBookModel(): ProductFormModel {
  return {
    ...emptyProductForm(),
    type: 'BOOK',
    title: 'Clean Code',
    category: 'Software',
    description: 'Condition: New',
    barcode: '9780132350884',
    height: 23,
    width: 17,
    length: 2,
    weight: 0.7,
    originalValue: 100000,
    currentPrice: 90000,
    qtyStock: 5,
    authors: 'Robert C. Martin',
    coverType: 'PAPERBACK',
    publisher: 'Prentice Hall',
    publicationDate: '2008-08-01',
  };
}

/** Text of the message under a field of the form; empty when there is none. */
function messageOf(fixture: ComponentFixture<unknown>, field: string): string {
  const label = (fixture.nativeElement as HTMLElement).querySelector(`#${field}`)!.closest('label')!;
  return label.querySelector('app-field-error')!.textContent!.trim();
}

describe('ProductFormComponent (Strategy registry + NgComponentOutlet)', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProductFormComponent],
    }).compileComponents();
  });

  it('renders type options from registry and dynamically swaps subtype fields', async () => {
    const fixture = TestBed.createComponent(ProductFormComponent);
    fixture.componentRef.setInput('model', validBookModel());
    fixture.detectChanges();
    await fixture.whenStable();

    const options: any[] = Array.from(fixture.nativeElement.querySelectorAll('#type option'));
    expect(options.map((el) => el.value)).toEqual(['BOOK', 'NEWSPAPER', 'CD', 'DVD']);
    expect(options.map((el) => el.textContent.trim())).toEqual(['Book', 'Newspaper', 'CD', 'DVD']);
    expect(fixture.nativeElement.querySelector('#authors')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('#tracks')).toBeNull();

    // Switch to CD
    fixture.componentInstance.model.type = 'CD';
    fixture.detectChanges();
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('#authors')).toBeNull();
    expect(fixture.nativeElement.querySelector('#tracks')).not.toBeNull();

    // Switch to NEWSPAPER
    fixture.componentInstance.model.type = 'NEWSPAPER';
    fixture.detectChanges();
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('#editorInChief')).not.toBeNull();

    // Switch to DVD
    fixture.componentInstance.model.type = 'DVD';
    fixture.detectChanges();
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('#director')).not.toBeNull();
  });

  it('registers dynamic subtype controls with parent NgForm for validation', async () => {
    const fixture = TestBed.createComponent(ProductFormComponent);
    const model = validBookModel();
    model.authors = ''; // missing required subtype field
    fixture.componentRef.setInput('model', model);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const ngForm = fixture.debugElement.query(By.directive(NgForm)).injector.get(NgForm);
    expect(ngForm.controls['authors']).toBeDefined();
    expect(ngForm.invalid).toBeTrue();

    const saved = jasmine.createSpy('save');
    fixture.componentInstance.save.subscribe(saved);
    const submitBtn: HTMLButtonElement = fixture.nativeElement.querySelector('button[type="submit"]');
    submitBtn.click();
    fixture.detectChanges();
    expect(saved).not.toHaveBeenCalled();
    expect(messageOf(fixture, 'authors')).toBe('This field is required.');

    // Fill required subtype field
    const authorsInput: HTMLInputElement = fixture.nativeElement.querySelector('#authors');
    authorsInput.value = 'Robert C. Martin';
    authorsInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(ngForm.valid).toBeTrue();
    expect(messageOf(fixture, 'authors')).toBe('');
    submitBtn.click();
    expect(saved).toHaveBeenCalledTimes(1);
  });

  async function submitted(change: Partial<ProductFormModel>, inputs: Record<string, unknown> = {}) {
    const fixture = TestBed.createComponent(ProductFormComponent);
    fixture.componentRef.setInput('model', { ...validBookModel(), ...change });
    for (const [name, value] of Object.entries(inputs)) fixture.componentRef.setInput(name, value);
    const saved = jasmine.createSpy('save');
    fixture.componentInstance.save.subscribe(saved);
    for (let i = 0; i < 2; i++) {
      fixture.detectChanges();
      await fixture.whenStable();
    }
    fixture.nativeElement.querySelector('button[type="submit"]').click();
    fixture.detectChanges();
    return { fixture, saved };
  }

  it('shows the reason under each invalid field and keeps the data', async () => {
    const { fixture, saved } = await submitted({ title: '', barcode: '978X', weight: 0, originalValue: 100000.5 });
    expect(saved).not.toHaveBeenCalled();
    expect(messageOf(fixture, 'title')).toBe('This field is required.');
    expect(messageOf(fixture, 'barcode')).toBe('Enter digits only.');
    expect(messageOf(fixture, 'weight')).toBe('The value must be at least 0.001.');
    expect(messageOf(fixture, 'originalValue')).toBe('Enter a whole number.');
    expect(messageOf(fixture, 'publisher')).toBe('');
    expect(fixture.componentInstance.model.publisher).toBe('Prentice Hall');
  });

  it('refuses a price outside 60%-120% of the original value', async () => {
    const { fixture, saved } = await submitted({ currentPrice: 59999 });
    expect(saved).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Current price must be between 60% and 120%');
  });

  it('checks the format of the tracks of a CD', async () => {
    const cd: Partial<ProductFormModel> = { type: 'CD', artists: 'A', recordLabel: 'R', genre: 'Pop' };
    const wrong = await submitted({ ...cd, tracks: 'Sunrise | 3:45\nMoon - 4:05' });
    expect(wrong.saved).not.toHaveBeenCalled();
    expect(messageOf(wrong.fixture, 'tracks')).toContain('Write one track per line');
    const right = await submitted({ ...cd, tracks: 'Sunrise | 3:45\nMoon | 4:05\n' });
    expect(right.saved).toHaveBeenCalledTimes(1);
  });

  it('asks for a reason only when the stock changes', async () => {
    const editing = { editing: true, originalQty: 5 };
    const wrong = await submitted({ qtyStock: 8 }, editing);
    expect(wrong.saved).not.toHaveBeenCalled();
    expect(messageOf(wrong.fixture, 'stockChangeReason')).toBe('This field is required.');
    const same = await submitted({ qtyStock: 5 }, editing);
    expect(same.saved).toHaveBeenCalledTimes(1);
  });

  it('shows an error of the server under its field', async () => {
    const { fixture } = await submitted({});
    fixture.componentRef.setInput('serverErrors', { barcode: 'Barcode 9780132350884 is already used by another product.' });
    fixture.detectChanges();
    expect(messageOf(fixture, 'barcode')).toContain('already used');
  });
});

describe('Manager screens (ISP narrow API tokens)', () => {
  function banner(): Banner | null {
    let last: Banner | null = null;
    TestBed.inject(NotificationService).message$.subscribe((value) => (last = value)).unsubscribe();
    return last;
  }

  function successText(): string | undefined {
    const shown = banner();
    return shown?.kind === 'success' ? shown.text : undefined;
  }

  it('AddProductScreen works with only ProductCreateApi provided', async () => {
    const stubCreate: ProductCreateApi = {
      addProduct: jasmine.createSpy('addProduct').and.returnValue(of(99)),
    };
    await TestBed.configureTestingModule({
      imports: [AddProductScreen],
      providers: [provideRouter([]), { provide: PRODUCT_CREATE_API, useValue: stubCreate }],
    }).compileComponents();

    const router = TestBed.inject(Router);
    spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));

    const fixture = TestBed.createComponent(AddProductScreen);
    fixture.detectChanges();
    fixture.componentInstance.create(validBookModel());
    expect(stubCreate.addProduct).toHaveBeenCalledTimes(1);
    expect(router.navigate).toHaveBeenCalledWith(['/manager/products', 99]);
    expect(successText()).toBe('Product created successfully.');
  });

  it('AddProductScreen keeps the form and passes the field error of the server on', async () => {
    const message = 'Barcode 9780132350884 is already used by another product.';
    const refused = new HttpErrorResponse({
      status: 400,
      error: { code: 'VALIDATION_ERROR', message, details: { barcode: message } },
    });
    await TestBed.configureTestingModule({
      imports: [AddProductScreen],
      providers: [
        provideRouter([]),
        { provide: PRODUCT_CREATE_API, useValue: { addProduct: () => throwError(() => refused) } },
      ],
    }).compileComponents();
    const screen = TestBed.createComponent(AddProductScreen).componentInstance;

    screen.create(validBookModel());

    expect(screen.saving).toBeFalse();
    expect(screen.serverErrors).toEqual({ barcode: message });
  });

  it('EditProductScreen works with only ProductEditApi provided', async () => {
    const stubEdit: ProductEditApi = {
      getProductForEdit: jasmine.createSpy('getProductForEdit').and.returnValue(of(validBookModel())),
      updateProduct: jasmine.createSpy('updateProduct').and.returnValue(of(void 0)),
    };
    await TestBed.configureTestingModule({
      imports: [EditProductScreen],
      providers: [provideRouter([]), { provide: PRODUCT_EDIT_API, useValue: stubEdit }],
    }).compileComponents();

    const fixture = TestBed.createComponent(EditProductScreen);
    fixture.detectChanges();
    expect(stubEdit.getProductForEdit).toHaveBeenCalledTimes(1);
    expect(fixture.componentInstance.model?.title).toBe('Clean Code');
    spyOn(TestBed.inject(Router), 'navigate').and.returnValue(Promise.resolve(true));
    fixture.componentInstance.saveChanges(validBookModel());
    expect(successText()).toBe('Product updated successfully.');
  });

  it('ManageProductScreen works with only ProductCatalogApi provided', async () => {
    const stubCatalog: ProductCatalogApi = {
      getProducts: jasmine.createSpy('getProducts').and.returnValue(of(new Page<ManagedProduct>())),
      deleteProducts: jasmine.createSpy('deleteProducts'),
    };
    await TestBed.configureTestingModule({
      imports: [ManageProductScreen],
      providers: [provideRouter([]), { provide: PRODUCT_CATALOG_API, useValue: stubCatalog }],
    }).compileComponents();

    const fixture = TestBed.createComponent(ManageProductScreen);
    fixture.detectChanges();
    expect(stubCatalog.getProducts).toHaveBeenCalledWith(1);
  });

  async function catalogScreen(api: Partial<ProductCatalogApi>) {
    await TestBed.configureTestingModule({
      imports: [ManageProductScreen],
      providers: [provideRouter([]), { provide: PRODUCT_CATALOG_API, useValue: api }],
    }).compileComponents();
    return TestBed.createComponent(ManageProductScreen).componentInstance;
  }

  it('ManageProductScreen selects at most 10 products', async () => {
    const screen = await catalogScreen({});
    for (let id = 1; id <= 11; id++) screen.toggle(id);
    expect(screen.selectedIds.length).toBe(10);
    expect(banner()).toEqual({ kind: 'error', text: 'You can delete at most 10 products at a time.' });
  });

  it('ManageProductScreen deletes only after the confirmation and shows the result', async () => {
    const result = { deletedCount: 2, deactivatedCount: 1, failedIds: [], message: '2 products deleted, 1 deactivated.' };
    const deleteProducts = jasmine.createSpy('deleteProducts').and.returnValue(of(result));
    const screen = await catalogScreen({ deleteProducts, getProducts: () => of(new Page<ManagedProduct>()) });
    screen.selectedIds = [1, 2, 3];
    const confirmation = spyOn(window, 'confirm').and.returnValue(false);

    screen.deleteSelected();
    expect(deleteProducts).not.toHaveBeenCalled();

    confirmation.and.returnValue(true);
    screen.deleteSelected();
    expect(deleteProducts).toHaveBeenCalledOnceWith([1, 2, 3]);
    expect(successText()).toBe('2 products deleted, 1 deactivated.');
    expect(screen.selectedIds).toEqual([]);
  });
});
