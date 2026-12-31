package backend.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It only holds the answer; ProductDetailAssembler builds it and
 *     DetailSectionBuilder formats the texts.
 *   - OCP: Conforms. It does not know the product types, so a new type does not change it.
 *   - ISP: Conforms. The answer holds only what the detail screens read; the raw fields that repeated
 *     the values of the sections are gone.
 */
/*
 * Coupling:
 *   - ProductStockInfoDTO, DetailSectionDTO: Data coupling. Holds finished parts of the answer.
 * Cohesion: Functional. Describes the detail of one product.
 */
/**
 * Detail of one product, already split into display sections, so that the screen needs no
 * type check. stockInfo is left out for the Customer.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductDetailDTO(int id, String title, String type, String category, int currentPrice,
        String imageUrl, ProductStockInfoDTO stockInfo, List<DetailSectionDTO> sections) {
}
