package com.sourceproject.service;

import com.sourceproject.model.Master;
import com.sourceproject.model.Role;
import com.sourceproject.model.Service;
import com.sourceproject.storage.FileStorage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MasterService implements Serializable {
    private static final String FILE_NAME = "masters.dat";

    private List<Master> masters = new ArrayList<>();

    public MasterService() {
        masters = (List<Master>) FileStorage.loadListRaw(FILE_NAME);
    }


    public Master addMaster(String name, String phone, String password,
                            String specialization, int experience, double rating,
                            UserService userService) {

        Master master = new Master(
                name,
                phone,
                password,
                specialization,
                experience,
                rating
        );

        masters.add(master);
        userService.addMasterUser(master);
        save();

        return master;
    }


    public Master getMasterById(int id) {
        return masters.stream()
                .filter(m -> m.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Master> getAllMasters() {
        return masters;
    }

    public List<Master> findBySpecialization(String specPart) {
        String lower = specPart.toLowerCase();
        return masters.stream()
                .filter(m -> m.getSpecialization().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public void addServiceToMaster(Master master, Service service) {
        master.addService(service);
    }

    public List<Master> sortByRatingDesc() {
        return masters.stream()
                .sorted(Comparator.comparingDouble(Master::getRating).reversed())
                .collect(Collectors.toList());
    }

    /** пересчёт рейтинга методом взвешенных показателей */
    public void recalculateRatings() {
        for (Master m : masters) {
            m.calculateRating(0.4, 0.4, 0.2);
        }
    }

    public void save() {
        FileStorage.saveList(masters, FILE_NAME);
    }
}
