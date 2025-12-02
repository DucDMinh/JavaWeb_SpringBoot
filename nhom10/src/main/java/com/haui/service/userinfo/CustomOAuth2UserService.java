package com.haui.service.userinfo;

import com.haui.model.Role;
import com.haui.model.User;
import com.haui.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UserService userService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {

        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> attrs = oAuth2User.getAttributes();
        String provider = userRequest.getClientRegistration().getRegistrationId();

        Role role = userService.getRoleByName("USER");
        if (role == null) {
            Role newRole = new Role();
            newRole.setName("USER");
            role = userService.saveRole(newRole);
        }

        // ====================== GOOGLE LOGIN ======================
        if (provider.equals("google")) {

            String email = (String) attrs.get("email");
            String name = (String) attrs.get("name");
            String picture = (String) attrs.get("picture");

            if (email == null)
                throw new OAuth2AuthenticationException("Google email null");

            User user = userService.getUserByEmail(email);

            if (user == null) {
                user = new User();
                user.setEmail(email);
                user.setUsername(email);
                user.setFullName(name);
                user.setAvatar(picture);
                user.setProvider("GOOGLE");
                user.setRole(role);
                userService.save(user);
            }

            return new DefaultOAuth2User(
                    Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")),
                    attrs,
                    "email");
        }

        throw new OAuth2AuthenticationException("Unknown provider");
    }
}
