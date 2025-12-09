package com.abhijeet.tms.service;

import com.abhijeet.tms.dto.CreateLoadRequest;
import com.abhijeet.tms.dto.LoadResponse;
import com.abhijeet.tms.entity.Load;
import com.abhijeet.tms.entity.LoadStatus;
import com.abhijeet.tms.entity.WeightUnit;
import com.abhijeet.tms.exception.ResourceNotFoundException;
import com.abhijeet.tms.repository.LoadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LoadService {

    private final LoadRepository loadRepository;

    public LoadResponse createLoad(CreateLoadRequest request) {
        Load load = new Load();
        load.setShipperId(request.getShipperId());
        load.setLoadingCity(request.getLoadingCity());
        load.setUnloadingCity(request.getUnloadingCity());
        load.setLoadingDate(request.getLoadingDate());
        load.setProductType(request.getProductType());
        load.setWeight(request.getWeight());
        load.setWeightUnit(WeightUnit.valueOf(request.getWeightUnit().toUpperCase()));
        load.setTruckType(request.getTruckType());
        load.setNoOfTrucks(request.getNoOfTrucks());

        load = loadRepository.save(load);
        return convertToResponse(load);
    }

    public LoadResponse getLoadById(UUID loadId) {
        Load load = loadRepository.findById(loadId)
                .orElseThrow(() -> new ResourceNotFoundException("Load not found with ID: " + loadId));
        return convertToResponse(load);
    }

    public List<LoadResponse> getAllLoads(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Load> loads = loadRepository.findAll(pageable);
        return loads.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<LoadResponse> getLoadsByShipper(String shipperId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<Load> loads = loadRepository.findByShipperId(shipperId);
        return loads.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public LoadResponse cancelLoad(UUID loadId) {
        Load load = loadRepository.findById(loadId)
                .orElseThrow(() -> new ResourceNotFoundException("Load not found with ID: " + loadId));

        if (load.getStatus() == LoadStatus.BOOKED) {
            throw new RuntimeException("Cannot cancel a booked load");
        }

        load.setStatus(LoadStatus.CANCELLED);
        load = loadRepository.save(load);
        return convertToResponse(load);
    }

    private LoadResponse convertToResponse(Load load) {
        LoadResponse response = new LoadResponse();
        response.setLoadId(load.getLoadId());
        response.setShipperId(load.getShipperId());
        response.setLoadingCity(load.getLoadingCity());
        response.setUnloadingCity(load.getUnloadingCity());
        response.setLoadingDate(load.getLoadingDate());
        response.setProductType(load.getProductType());
        response.setWeight(load.getWeight());
        response.setWeightUnit(load.getWeightUnit().name());
        response.setTruckType(load.getTruckType());
        response.setNoOfTrucks(load.getNoOfTrucks());
        response.setStatus(load.getStatus().name());
        response.setDatePosted(load.getDatePosted());
        return response;
    }
}