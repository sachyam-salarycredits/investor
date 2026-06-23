package com.monexo.serviceimpl;

import java.util.ArrayList;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.monexo.config.jwt.JwtTokenUtil;
import com.monexo.entity.DAOUser;
import com.monexo.jwt.JwtResponse;
import com.monexo.jwt.UserDTO;
import com.monexo.repository.UserDao;



@Service
public class JwtUserDetailsService implements UserDetailsService {
	@Autowired
	private AuthenticationManager authenticationManager;
	
	@Autowired
	private UserDao userDao;

	@Autowired
	private PasswordEncoder bcryptEncoder;
	@Autowired
	private JwtTokenUtil jwtTokenUtil;
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		DAOUser user = userDao.findByUsername(username);
		if (user == null) {
			throw new UsernameNotFoundException("User not found with username: " + username);
		}
		return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(),
				new ArrayList<>());
	}
	
	public DAOUser save(UserDTO user) {
		
		UUID uuid = UUID.randomUUID();
		DAOUser newUser = new DAOUser();
		String recordId = uuid.toString();
		newUser.setRecordId(recordId);
		newUser.setUsername(user.getUsername());
		newUser.setPassword(bcryptEncoder.encode(recordId));
		return userDao.save(newUser);
	}
	
	
	public JwtResponse authentication(String username,String password) {
		try {
			authenticate(username, password);
			final UserDetails userDetails = loadUserByUsername(username);

			final String token = jwtTokenUtil.generateToken(userDetails);

			return new JwtResponse(token);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
       return null;
		
	}
	
	private void authenticate(String username, String password) throws Exception {
		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
		} catch (DisabledException e) {
			throw new Exception("USER_DISABLED", e);
		} catch (BadCredentialsException e) {
			throw new Exception("INVALID_CREDENTIALS", e);
		}
	}
}