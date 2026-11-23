import { AsyncPipe } from '@angular/common';
import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { CartService } from '../../services/cart.service';

/** Common header of ScreenStandardization 2.2: customer and staff variants. */
@Component({
  selector: 'app-header',
  standalone: true,
  imports: [RouterLink, AsyncPipe],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {

  constructor(private router: Router, private auth: AuthService, protected cart: CartService) {
    cart.refreshCount();
  }

  get isStaff(): boolean {
    return this.auth.loggedIn && this.router.url.startsWith('/manager');
  }

  logOut(): void {
    this.auth.logout().subscribe();
  }

  get home(): string {
    return this.isStaff ? '/manager/products' : '/products';
  }
}
