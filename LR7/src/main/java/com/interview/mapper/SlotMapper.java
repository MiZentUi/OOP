package com.interview.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.interview.entity.Slot;
import com.interview.model.SlotRequest;
import com.interview.model.SlotResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SlotMapper {
    SlotResponse toSlotResponse(Slot slot);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "interviewer", ignore = true)
    Slot fromSlotRequest(SlotRequest slotRequest);

    List<SlotResponse> toSlotResponseList(List<Slot> slots);
}
