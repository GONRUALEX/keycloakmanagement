package com.authenticate.keycloak.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.authenticate.keycloak.dto.UserDto;
import com.authenticate.keycloak.util.KeycloackProvider;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class KeycloakServiceImp implements IKeycloakService {

	@Override
	public List<UserRepresentation> findAllUsers() {
		return KeycloackProvider.getUserResource().list();
	}

	@Override
	public List<UserRepresentation> searchUserByUsername(String username) {
		return KeycloackProvider.getUserResource().searchByUsername(username, true);
	}

	@Override
	public String createUser(@NonNull UserDto userDto) {
		int status = 0;
		UsersResource userResource = KeycloackProvider.getUserResource();
		UserRepresentation userRepresentation = new UserRepresentation();
		userRepresentation.setFirstName(userDto.getFirstName());
		userRepresentation.setLastName(userDto.getLastName());
		userRepresentation.setEmail(userDto.getEmail());
		userRepresentation.setUsername(userDto.getUsername());
		userRepresentation.setEmailVerified(Boolean.TRUE);
		userRepresentation.setEnabled(Boolean.TRUE);

		Response response = userResource.create(userRepresentation);
		status = response.getStatus();
		if (status == 201) {
			String path = response.getLocation().getPath();
			String userId = path.substring(path.lastIndexOf("/") + 1);
			CredentialRepresentation credentialRepresentation = new CredentialRepresentation();
			credentialRepresentation.setTemporary(Boolean.FALSE);
			credentialRepresentation.setType(OAuth2Constants.PASSWORD);
			credentialRepresentation.setValue(userDto.getPassword());

			userResource.get(userId).resetPassword(credentialRepresentation);

			RealmResource realmResource = KeycloackProvider.getRealmResource();

			List<RoleRepresentation> roleRepresentations = null;

			if (userDto.getRoles() == null || userDto.getRoles().isEmpty()) {
				roleRepresentations = List.of(realmResource.roles().get("userRealm").toRepresentation());
			} else {
				roleRepresentations = new ArrayList<>();

				if (userDto.getRoles() != null) {
					for (String roleName : userDto.getRoles()) {
						try {
							RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();
							roleRepresentations.add(role);
						} catch (Exception e) {
							// El rol no existe en Keycloak o error de conexión
							// Loguear o ignorar según tu lógica de negocio
						}
					}
				}
				
				realmResource.users()
				.get(userId)
				.roles()
				.realmLevel()
				.add(roleRepresentations);
				return "usuario añadido";
			}

		}else if(status==409) {
			log.error("usuario existe");
			return "usuario existe";
		}else {
			log.error("habla ocn el administrador");
			return "habla con el administrador";
		}
		return null;

	}

	@Override
	public void deleteUser(String userId) {
		KeycloackProvider.getUserResource()
		.get(userId)
		.remove();

	}

	@Override
	public void updateUser(String userId,@NotNull UserDto userDto) {
		CredentialRepresentation credentialRepresentation = new CredentialRepresentation();
		credentialRepresentation.setTemporary(Boolean.FALSE);
		credentialRepresentation.setType(OAuth2Constants.PASSWORD);
		credentialRepresentation.setValue(userDto.getPassword());
		
		UserRepresentation userRepresentation = new UserRepresentation();
		userRepresentation.setFirstName(userDto.getFirstName());
		userRepresentation.setLastName(userDto.getLastName());
		userRepresentation.setEmail(userDto.getEmail());
		userRepresentation.setUsername(userDto.getUsername());
		userRepresentation.setEmailVerified(Boolean.TRUE);
		userRepresentation.setEnabled(Boolean.TRUE);
		userRepresentation.setCredentials(Collections.singletonList(credentialRepresentation));
		
		UserResource userResource = KeycloackProvider.getUserResource().get(userId);
		userResource.update(userRepresentation);
		
	}

}
