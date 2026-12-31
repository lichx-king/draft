package backend.services.productmanage;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import backend.dto.ProductFormDTO;

/*
 * Design Decision (Focused formatter helper, no GoF pattern):
 *   - Rationale: ProductFormDTO already holds every value a Product Manager can edit, common and
 *     type-specific, so comparing two forms covers all product types without a Strategy or Visitor.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Formats only the summary of changed product fields for audit history.
 *   - OCP: Conforms. A new form field is compared without changing this class.
 */
/*
 * Coupling:
 *   - ProductFormDTO: Stamp coupling; reads every component of the record.
 * Cohesion: Functional. Compares before/after snapshots and builds one summary string.
 */
/** Formats old and new values of the edited fields for {@code ProductHistory.details} (UC12). */
@Component
public class ProductChangeFormatter {

    /** Returns "field: old -> new" for each changed field, separated by "; ", or "No changes". */
    public String describeChanges(ProductFormDTO before, ProductFormDTO after) {
        List<String> changes = new ArrayList<>();
        for (RecordComponent field : ProductFormDTO.class.getRecordComponents()) {
            Object oldValue = valueOf(field, before);
            Object newValue = valueOf(field, after);
            if (!Objects.equals(oldValue, newValue)) {
                changes.add(field.getName() + ": " + oldValue + " -> " + newValue);
            }
        }
        return changes.isEmpty() ? "No changes" : String.join("; ", changes);
    }

    private static Object valueOf(RecordComponent field, ProductFormDTO form) {
        try {
            return field.getAccessor().invoke(form);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read " + field.getName(), e);
        }
    }
}
