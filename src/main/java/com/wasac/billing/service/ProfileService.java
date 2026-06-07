package com.wasac.billing.service;

import com.wasac.billing.dto.ChangePasswordRequest;
import com.wasac.billing.dto.UpdateProfileRequest;
import com.wasac.billing.dto.UserDto;

public interface ProfileService {
    UserDto getCurrentProfile();
    UserDto updateProfile(UpdateProfileRequest request);
    void changePassword(ChangePasswordRequest request);
}
