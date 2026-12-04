package com.brlinhares.carcassgrading.service;

import com.brlinhares.carcassgrading.dto.UserDto;
import com.brlinhares.carcassgrading.exception.BusinessRuleException;
import com.brlinhares.carcassgrading.exception.NotFoundException;
import com.brlinhares.carcassgrading.model.AuditAction;
import com.brlinhares.carcassgrading.model.Role;
import com.brlinhares.carcassgrading.model.User;
import com.brlinhares.carcassgrading.repository.SupplierRepository;
import com.brlinhares.carcassgrading.repository.UserRepository;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/** User registration (RF04). Passwords are stored only as BCrypt hashes (RNF03). */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository users;
    private final SupplierRepository suppliers;
    private final PasswordEncoder passwordEncoder;
    private final AuditService audit;

    @Transactional(readOnly = true)
    public Page<UserDto.Response> list(Pageable pageable) {
        return users.findAll(pageable).map(UserDto.Response::of);
    }

    @Transactional
    public UserDto.Response create(UserDto.Request request) {
        if (users.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessRuleException("RF04", "Já existe um usuário com este e-mail.");
        }
        if (!StringUtils.hasText(request.password())) {
            throw new BusinessRuleException("RF04", "Informe a senha do novo usuário.");
        }
        User user = new User();
        user.setCreatedAt(OffsetDateTime.now());
        user.setActive(true);
        apply(user, request);
        UserDto.Response response = UserDto.Response.of(users.save(user));
        audit.record("User", user.getId(), AuditAction.CREATE, null, response);
        return response;
    }

    @Transactional
    public UserDto.Response update(Long id, UserDto.Request request) {
        User user = users.findById(id).orElseThrow(() -> new NotFoundException("User", id));
        UserDto.Response before = UserDto.Response.of(user);
        if (!user.getEmail().equalsIgnoreCase(request.email()) && users.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessRuleException("RF04", "Já existe um usuário com este e-mail.");
        }
        apply(user, request);
        UserDto.Response after = UserDto.Response.of(user);
        audit.record("User", id, AuditAction.UPDATE, before, after);
        return after;
    }

    @Transactional
    public UserDto.Response setActive(Long id, boolean active) {
        User user = users.findById(id).orElseThrow(() -> new NotFoundException("User", id));
        UserDto.Response before = UserDto.Response.of(user);
        user.setActive(active);
        UserDto.Response after = UserDto.Response.of(user);
        audit.record("User", id, AuditAction.UPDATE, before, after);
        return after;
    }

    private void apply(User user, UserDto.Request request) {
        user.setName(request.name());
        user.setEmail(request.email().trim().toLowerCase());
        user.setRole(request.role());
        user.setCrmv(request.crmv());
        if (StringUtils.hasText(request.password())) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        if (request.role() == Role.PRODUCER) {
            if (request.supplierId() == null) {
                throw new BusinessRuleException("RN26", "Usuário produtor precisa estar ligado a um fornecedor.");
            }
            user.setSupplier(suppliers.findById(request.supplierId())
                    .orElseThrow(() -> new NotFoundException("Supplier", request.supplierId())));
        } else {
            user.setSupplier(null);
        }
    }
}
