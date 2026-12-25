package dev.wassim.lexi.features.auth.mapper;

import dev.wassim.lexi.features.auth.dto.request.RegisterRequestDTO;
import dev.wassim.lexi.features.user.model.entity.User;
import dev.wassim.lexi.features.user.model.enums.AccountStatus;
import dev.wassim.lexi.features.user.model.enums.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.util.Locale;

@Mapper(componentModel = "spring", imports = {Instant.class, Locale.class, AccountStatus.class, Role.class})
public interface RegisterMapper {

    @Mapping(target = "email", expression = "java(request.email().trim().toLowerCase(Locale.ROOT))")
    @Mapping(target = "firstName", expression = "java(request.firstName().trim())")
    @Mapping(target = "lastName", expression = "java(request.lastName().trim())")
    @Mapping(target = "username", expression = "java(request.username().trim())")
    @Mapping(target = "passwordHash", source = "encodedPassword")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletionRequestedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    User toEntity(RegisterRequestDTO request, String encodedPassword);
}
