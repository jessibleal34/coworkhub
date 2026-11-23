   

package com.coworkhub.business.service;

import java.util.List;

import com.coworkhub.persistence.entity.UserAccount;

public interface UserAccountService {

    List<UserAccount> findAll();

    UserAccount findById(Long id);

    UserAccount save(UserAccount userAccount);

    void delete(Long id);
}

