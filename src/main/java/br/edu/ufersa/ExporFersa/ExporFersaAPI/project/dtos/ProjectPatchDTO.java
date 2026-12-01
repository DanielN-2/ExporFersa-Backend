package br.edu.ufersa.ExporFersa.ExporFersaAPI.project.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProjectPatchDTO(
        String projectName,

        @Size(min = 1, message = "O projeto precisa ter pelo menos um autor!")
        List<@NotBlank(message = "O nome dos autores não pode ser vazio!") String> authors,

        @Pattern(
                regexp = "^https?://.+",
                message = "A URL do vídeo deve ser um link válido!"
        )
        String videoURL,

        @Size(
                max = 1000,
                message = "O resumo não pode possuir mais de 1000 caracteres!"
        )
        String summary,

        @Size(
                max = 5000,
                message = "A descrição não pode possuir mais de 5000 caracteres!"
        )
        String description,
        ProjectCategoryDTO category
) {
}
