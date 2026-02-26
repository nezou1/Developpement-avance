package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.mapper;

import org.mapstruct.Mapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;

/**
 * Ex. 2 – MapStruct. UserMapper (si DTO utilisateur).
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto.UserDto toDto(User user);
}
