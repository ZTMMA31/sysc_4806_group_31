package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.entities.Room;
import com.github.ztmma31.cpm.app.entities.RoomRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/coordinator/rooms")
public class CoordinatorRoomController {

    private final RoomRepository roomRepository;

    public CoordinatorRoomController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    // Display all rooms
    @GetMapping
    public String listRooms(Model model) {
        model.addAttribute("rooms", roomRepository.findAll());
        return "/coordinator/rooms";
    }

    // Add new room
    @PostMapping
    public String addRoom(@RequestParam String name, @RequestParam(required = false) String location, RedirectAttributes redirect) {
        name = name.trim();

        if (name.isBlank()) {
            redirect.addFlashAttribute("error", "Room name is required.");
            return "redirect:/coordinator/rooms";
        }

        if (roomRepository.existsByNameIgnoreCase(name)) {
            redirect.addFlashAttribute("error", "A room with that name already exists.");
            return "redirect:/coordinator/rooms";
        }

        Room room = new Room();
        room.setName(name);
        room.setLocation(location == null || location.isBlank() ? null : location.trim());
        room.setAvailable(true);

        roomRepository.save(room);
        redirect.addFlashAttribute("status", "Room added successfully.");
        return "redirect:/coordinator/rooms";
    }

    // Edit an existing room
    @PostMapping("/{id}/edit")
    public String editRoom(@PathVariable Long id, @RequestParam String name, @RequestParam(required = false) String location, RedirectAttributes redirect) {
        Room room = roomRepository.findById(id).orElse(null);

        if (room == null) {
            redirect.addFlashAttribute("error", "Room not found.");
            return "redirect:/coordinator/rooms";
        }

        name = name.trim();

        if (name.isBlank()) {
            redirect.addFlashAttribute("error", "Room name is required.");
            return "redirect:/coordinator/rooms";
        }

        var existingRoom = roomRepository.findByNameIgnoreCase(name);

        if (existingRoom.isPresent() && !existingRoom.get().getId().equals(id)) {
            redirect.addFlashAttribute("error", "Another room already uses that name.");
            return "redirect:/coordinator/rooms";
        }

        room.setName(name);
        room.setLocation(location == null || location.isBlank() ? null : location.trim());

        roomRepository.save(room);

        redirect.addFlashAttribute("status", "Room updated successfully.");
        return "redirect:/coordinator/rooms";
    }

    // Enable/Disable a room
    @PostMapping("/{id}/toggle")
    public String toggleRoom(@PathVariable Long id, RedirectAttributes redirect) {
        Room room = roomRepository.findById(id).orElse(null);

        if (room == null) {
            redirect.addFlashAttribute("error", "Room not found.");
            return "redirect:/coordinator/rooms";
        }

        room.setAvailable(!room.isAvailable());
        roomRepository.save(room);

        redirect.addFlashAttribute("status", room.isAvailable() ? "Room is now available." : "Room is now unavailable.");
        return "redirect:/coordinator/rooms";
    }
}
