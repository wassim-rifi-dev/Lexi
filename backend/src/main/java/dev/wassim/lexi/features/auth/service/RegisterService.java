package dev.wassim.lexi.features.auth.service;

import dev.wassim.lexi.features.auth.dto.request.RegisterRequestDTO;

public interface RegisterService {

    void register(RegisterRequestDTO request);
}
