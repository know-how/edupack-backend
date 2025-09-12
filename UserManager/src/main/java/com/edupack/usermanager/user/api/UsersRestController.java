package com.edupack.usermanager.user.api;

import com.edupack.commons.exceptions.AccessDeniedException;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.service.UserReaderService;
import com.edupack.usermanager.user.service.commands.CreateUserCommand;
import com.edupack.usermanager.user.service.create.CreateUserService;
import com.edupack.usermanager.user.service.commands.UpdateUserCommand;
import com.edupack.usermanager.user.service.update.UpdateUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Collection;

import static java.util.Objects.isNull;

@RestController
@Tag(name = "User Management")
@RequestMapping("/v1/user")
public class UsersRestController {

    private final CreateUserService createUserService;

    private final UserReaderService userReaderService;

    private final UpdateUserService updateUserService;

    public UsersRestController(CreateUserService createUserService, UserReaderService userReaderService,
                               UpdateUserService updateUserService) {
        this.createUserService = createUserService;
        this.userReaderService = userReaderService;
        this.updateUserService = updateUserService;
    }

    @PostMapping("/create-user")
    @Operation(summary = "Create user")
    public User createUser(@RequestBody CreateUserCommand createUserCommand) {
        return createUserService.execute(createUserCommand);
    }

    @PutMapping("/update-user/{userId}")
    @Operation(summary = "Update User Admin")
    public User updateUser(@RequestBody UpdateUserCommand updateUserCommand, @PathVariable long userId) {
        updateUserCommand.setId(userId);
        return updateUserService.update(updateUserCommand);
    }

    @PatchMapping("/activate-user/{userId}")
    @Operation(summary ="Disable or Enable User User Admin")
    public User changeUserStatus(@RequestParam boolean status, @PathVariable long userId) {
        return updateUserService.changeUserStatus(userId, status);
    }

    @PostMapping("/update-my-account/my-account")
    @Operation(summary ="Update My User Account")
    public User updateMyUserAccount(@RequestBody UpdateUserCommand updateUserCommand, Principal principal) {
        if (isNull(principal)) {
            throw new AccessDeniedException("Only logged in person can perform this task");
        }
        updateUserCommand.setUsername(principal.getName());
        return updateUserService.updateMyAccount(updateUserCommand);
    }

    @GetMapping("/all-users")
    @Operation(summary ="Get All Users")
    public Collection<User> getAllUsers() {
        return userReaderService.findAll();
    }

    @GetMapping("/get-user/{userId}")
    @Operation(summary ="Get one User")
    public User getOneById(@PathVariable long userId) {
        return userReaderService.findById(userId);
    }

    @GetMapping("/v1/users")
    @Operation(summary ="Get All Paginated Users")
    public Page<User> getAllPaginatedUsers(
            @RequestParam(value = "sort", required = false, defaultValue = "username") String sort,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(value = "order", required = false, defaultValue = "ASC") String direction,
            @RequestParam(name = "search", required = false) String search) {

        val pageable = PageRequest.of(page, size, Sort.Direction.fromString(direction), sort);
        return userReaderService.findAll(pageable, search);

    }

    @GetMapping("/my-profile")
    @Operation(summary ="Get User Profile")
    public User getProfile(Principal principal) {
        return userReaderService.findUser(0, principal.getName(), null);
    }

}
