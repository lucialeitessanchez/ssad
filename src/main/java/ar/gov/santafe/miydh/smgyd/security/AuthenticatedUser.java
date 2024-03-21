package ar.gov.santafe.miydh.smgyd.security;

import ar.gov.santafe.miydh.smgyd.data.User;
import ar.gov.santafe.miydh.smgyd.data.UserRepository;
import com.vaadin.flow.spring.security.AuthenticationContext;
import java.util.Optional;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AuthenticatedUser {

    private final UserRepository userRepository;
    private final AuthenticationContext authenticationContext;
    private Long nroFicha=0L;
    private Boolean permiteEdicion=false;

    public Long getNroFicha() {
        return nroFicha;
    }

    public void setNroFicha(Long nroFicha) {
        this.nroFicha = nroFicha;
    }
    
    public Boolean getPermiteEdicion() {
        return permiteEdicion;
    }

    public void setPermiteEdicion(Boolean permiteEdicion) {
        this.permiteEdicion = permiteEdicion;
    }

    public AuthenticatedUser(AuthenticationContext authenticationContext, UserRepository userRepository) {
        this.userRepository = userRepository;
        this.authenticationContext = authenticationContext;
    }

    @Transactional
    public Optional<User> get() {
        return authenticationContext.getAuthenticatedUser(UserDetails.class)
                .map(userDetails -> userRepository.findByUsername(userDetails.getUsername()));
    }

    public void logout() {
        authenticationContext.logout();
    }

}
