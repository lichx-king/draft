package backend.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import backend.dto.DeleteResultDTO;
import backend.dto.ProductFormDTO;
import backend.services.productmanage.AddProductService;
import backend.services.productmanage.DeleteProductService;
import backend.services.productmanage.UpdateProductService;

@ExtendWith(MockitoExtension.class)
class ProductManagementControllersTest {

    @Mock
    private AddProductService addProductService;
    @Mock
    private UpdateProductService updateProductService;
    @Mock
    private DeleteProductService deleteProductService;

    @Test
    void addProductController_delegatesAndWrapsGeneratedId() {
        ProductFormDTO dto = ProductFormDTO.builder().type("BOOK").title("Clean Architecture").build();
        when(addProductService.addProduct(dto, 7)).thenReturn(99);

        AddProductController controller = new AddProductController(addProductService);
        assertEquals(Map.of("id", 99), controller.addProduct(dto, 7));
    }

    @Test
    void updateProductController_delegatesGetAndPut() {
        ProductFormDTO dto = ProductFormDTO.builder().type("CD").title("Album").build();
        when(updateProductService.getProductForEdit(12)).thenReturn(dto);

        UpdateProductController controller = new UpdateProductController(updateProductService);
        assertEquals(dto, controller.getProductForEdit(12));

        controller.updateProduct(12, dto, 7);
        verify(updateProductService).updateProduct(12, dto, 7);
    }

    @Test
    void deleteProductController_delegatesBatchRequest() {
        DeleteResultDTO expected = new DeleteResultDTO(2, 0, List.of(), "2 products deleted, 0 deactivated.");
        when(deleteProductService.deleteProducts(List.of(1, 2), 7)).thenReturn(expected);

        DeleteProductController controller = new DeleteProductController(deleteProductService);
        assertEquals(expected, controller.deleteProducts(List.of(1, 2), 7));
    }
}
