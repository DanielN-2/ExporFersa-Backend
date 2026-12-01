package br.edu.ufersa.ExporFersa.ExporFersaAPI.project;

import br.edu.ufersa.ExporFersa.ExporFersaAPI.auth.Auth;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.event.Event;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.project.dtos.*;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.project.records.*;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.shared.records.ImageData;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
interface ProjectMapper {

    // DTO → Entity

    default Project toEntity(
            ProjectCreateDTO dto,
            Long eventId,
            UUID userId
    ) {
        if (dto == null) {
            return null;
        }

        return new Project(
            mapProjectName(dto.projectName()),
            mapAuthors(dto.authors()),
            mapVideoURL(dto.videoURL()),
            mapSummary(dto.summary()),
            mapDescription(dto.description()),
            new ArrayList<ImageData>(),
            mapProjectCategory(dto.category()),
            new Event(eventId),
            new Auth(userId)
        );
    }

    default ProjectName mapProjectName(String value) {
        return value == null ? null : new ProjectName(value);
    }

    default List<Author> mapAuthors(List<String> authors) {
        if (authors == null) {
            return null;
        }

        return authors.stream()
                .map(Author::new)
                .toList();
    }

    default ProjectCategory mapProjectCategory(ProjectCategoryDTO category) {
        return category == null
                ? null
                : ProjectCategory.valueOf(category.name());
    }

    default VideoURL mapVideoURL(String value) {
        return value == null ? null : new VideoURL(value);
    }

    default Summary mapSummary(String value) {
        return value == null ? null : new Summary(value);
    }

    default Description mapDescription(String value) {
        return value == null ? null : new Description(value);
    }

    default List<ImageData> mapImages(List<ImageData> images) {
        if (images == null) {
            return null;
        }

        return images.stream().map(i -> new ImageData(i.id(), i.imageURL(), i.title())).toList();
    }


    // Entity → DTO
    @Mapping(source = "event.name", target = "eventName")
    ProjectResponseDTO toResponse(Project entity);

    List<ProjectResponseDTO> toResponseList(List<Project> entities);

    default StatusDTO mapStatus(ProjectStatus status) {
        return status == null ? null : StatusDTO.fromDomain(status);
    }

    default String mapProjectName(ProjectName value) {
        return value == null ? null : value.value();
    }

    default List<String> mapAuthorsToStrings(List<Author> authors) {
        if (authors == null) {
            return null;
        }

        return authors.stream()
                .map(Author::name)
                .toList();
    }

    default String mapVideoURL(VideoURL value) {
        return value == null ? null : value.value();
    }

    default String mapSummary(Summary value) {
        return value == null ? null : value.value();
    }

    default String mapDescription(Description value) {
        return value == null ? null : value.value();
    }


    // PATCH

    default void updateEntityFromDto(
            ProjectPatchDTO dto,
            @MappingTarget Project project
    ) {
        if (dto == null) return;
        project.update(
                mapProjectName(dto.projectName()),
                mapAuthors(dto.authors()),
                mapVideoURL(dto.videoURL()),
                mapSummary(dto.summary()),
                mapDescription(dto.description()),
                mapProjectCategory(dto.category())
        );
    }
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageURL", ignore = true)
    void updateProjectImageFromDTO(ProjectImageUpdateDTO dto, @MappingTarget ImageData data);
    
}