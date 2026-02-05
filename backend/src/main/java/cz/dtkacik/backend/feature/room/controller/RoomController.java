package cz.dtkacik.backend.feature.room.controller;

import cz.dtkacik.backend.common.dto.PageDto;
import cz.dtkacik.backend.feature.room.domain.EquipmentType;
import cz.dtkacik.backend.feature.room.dto.CreateRoomDto;
import cz.dtkacik.backend.feature.room.dto.RoomDto;
import cz.dtkacik.backend.feature.room.dto.UpdateRoomDto;
import cz.dtkacik.backend.feature.room.service.RoomService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/v1/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public ResponseEntity<RoomDto> create(@RequestBody CreateRoomDto dto) {
        RoomDto created = roomService.create(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/rooms/" + created.id()))
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomDto> getById(@PathVariable Long id) {
        RoomDto dto = roomService.findById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/active")
    public ResponseEntity<PageDto<RoomDto>> getActive(
            @PageableDefault(size = 20, sort = "id") Pageable pageable,
            @RequestParam(name = "equipment", required = false) List<EquipmentType> equipment
    ) {
        return ResponseEntity.ok(roomService.findActive(pageable, equipment));
    }

    @GetMapping("/available")
    public ResponseEntity<PageDto<RoomDto>> getAvailable(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(name = "persons", defaultValue = "1") Integer persons,
            @RequestParam(name = "equipment", required = false) List<EquipmentType> equipment,
            @PageableDefault(size = 20, sort = "id")
            Pageable pageable
    ) {
        int effectivePersons = (persons == null || persons < 1) ? 1 : persons;
        return ResponseEntity.ok(
                roomService.findAvailable(from, to, effectivePersons, equipment, pageable)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoomDto> update(
            @PathVariable Long id,
            @RequestBody UpdateRoomDto dto) {
        RoomDto updated = roomService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/activation")
    public ResponseEntity<Void> changeActivation(
            @PathVariable Long id,
            @RequestParam boolean active) {
        roomService.changeActivation(id, active);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long id) {
        return roomService.getRoomPhoto(id);
    }

}