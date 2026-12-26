package tn.esprit.skycast.stationservice.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.skycast.stationservice.domain.Capteur;
import tn.esprit.skycast.stationservice.web.dto.CapteurDTO;

@Mapper(componentModel = "spring")
public interface ICapteurMapper {

    @Mapping(source = "station.id", target = "stationId")
    CapteurDTO toDTO(Capteur capteur);

    @Mapping(target = "station", ignore = true)
    Capteur toEntity(CapteurDTO capteurDTO);
}