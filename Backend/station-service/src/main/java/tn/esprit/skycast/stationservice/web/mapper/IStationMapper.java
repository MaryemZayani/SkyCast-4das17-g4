package tn.esprit.skycast.stationservice.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.skycast.stationservice.domain.Station;
import tn.esprit.skycast.stationservice.web.dto.StationDTO;

@Mapper(componentModel = "spring")
public interface IStationMapper {

    StationDTO toDTO(Station station);

    @Mapping(target = "capteurs", ignore = true)
    Station toEntity(StationDTO stationDTO);
}