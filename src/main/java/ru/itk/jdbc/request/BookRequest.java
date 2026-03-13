package ru.itk.jdbc.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Запрос для создания/обновления книги")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookRequest {

    @Schema(description = "Название книги")
    @JsonProperty("title")
    private String title;

    @Schema(description = "Автор книги")
    @JsonProperty("author")
    private String author;

    @Schema(description = "Год выпуска книги")
    @JsonProperty("publicationYear")
    private Integer publicationYear;

}
