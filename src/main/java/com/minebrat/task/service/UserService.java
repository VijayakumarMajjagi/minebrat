package com.minebrat.task.service;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minebrat.task.dto.AddressDto;
import com.minebrat.task.dto.UserDto;
import com.minebrat.task.entity.AddressEntity;
import com.minebrat.task.entity.UserEntity;
import com.minebrat.task.repositories.UserRepository;

@Service
public class UserService {
    private final UserRepository repo;

    public UserService(UserRepository repo) { this.repo = repo; }

    public Page<UserDto> list(Pageable pageable, String username, String city) {
        Specification<UserEntity> spec = Specification.where(null);

        if (username != null) {
            spec = spec.and((root, q, cb) ->
                cb.like(cb.lower(root.get("username")), "%" + username.toLowerCase() + "%"));
        }
        if (city != null) {
            spec = spec.and((root, q, cb) ->
                cb.equal(cb.lower(root.join("addresses").get("city")), city.toLowerCase()));
        }

        return repo.findAll(spec, pageable).map(this::toDto);
    }

    @Transactional
    public UserDto create(UserDto dto) {
        if (repo.existsByEmail(dto.email()))
            throw new IllegalArgumentException("Email already exists");

        UserEntity e = new UserEntity();
        e.setUsername(dto.username());
        e.setEmail(dto.email());

        if (dto.addresses() != null) {
            dto.addresses().forEach(a -> {
                AddressEntity ad = new AddressEntity();
                ad.setLine1(a.line1());
                ad.setCity(a.city());
                ad.setState(a.state());
                ad.setCountry(a.country());
                ad.setPostalCode(a.postalCode());
                e.addAddress(ad);
            });
        }

        return toDto(repo.save(e));
    }

    private UserDto toDto(UserEntity e) {
        var addrs = e.getAddresses().stream()
                .map(a -> new AddressDto(a.getId(), a.getLine1(), a.getCity(), a.getState(), a.getCountry(), a.getPostalCode()))
                .toList();
        return new UserDto(e.getId(), e.getUsername(), e.getEmail(), addrs);
    }
}

