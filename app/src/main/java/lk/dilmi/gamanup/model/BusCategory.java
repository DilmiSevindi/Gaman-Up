package lk.dilmi.gamanup.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BusCategory {
    private String categoryId;
    private String name;
    private String categoryImage;
}
