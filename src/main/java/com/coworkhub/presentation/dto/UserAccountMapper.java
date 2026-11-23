
package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.UserAccount;

public class UserAccountMapper {

    private UserAccountMapper() {
    }

    public static UserAccount toEntity(UserAccountRequest request) {

        UserAccount userAccount = new UserAccount();

        userAccount.setUsername(request.username());
        userAccount.setPassword(request.password());
        userAccount.setRole(request.role());

        return userAccount;
    }

    public static UserAccountResponse toResponse(UserAccount userAccount) {

        return new UserAccountResponse(
                userAccount.getId(),
                userAccount.getUsername(),
                userAccount.getRole()
        );
    }
}

