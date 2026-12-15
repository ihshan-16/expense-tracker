package com.expensetracker.expense_tracker.service;

import com.expensetracker.expense_tracker.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private UserRepository Userrepository;

    public UserService(UserRepository userrepository) {
        Userrepository = userrepository;
    }
}
