package com.apexforge.academy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

class JwtFilterTest {

  private JwtFilter filter;
  private JwtService jwt;
  private UserRepository users;
  private HttpServletRequest request;
  private HttpServletResponse response;
  private FilterChain chain;

  @BeforeEach
  void setUp() {
    jwt = new JwtService("MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
    users = mock(UserRepository.class);
    filter = new JwtFilter(jwt, users);
    request = mock(HttpServletRequest.class);
    response = mock(HttpServletResponse.class);
    chain = mock(FilterChain.class);
    SecurityContextHolder.clearContext();
  }

  @Test
  void shouldNotFilterReturnsTrueForErrorDispatcher() throws Exception {
    when(request.getDispatcherType()).thenReturn(DispatcherType.ERROR);
    assertThat(filter.shouldNotFilter(request)).isTrue();
  }

  @Test
  void shouldNotFilterReturnsFalseForRequestDispatcher() throws Exception {
    when(request.getDispatcherType()).thenReturn(DispatcherType.REQUEST);
    assertThat(filter.shouldNotFilter(request)).isFalse();
  }

  @Test
  void doFilterInternalWithNoAuthHeaderPassesThrough() throws Exception {
    when(request.getDispatcherType()).thenReturn(DispatcherType.REQUEST);
    when(request.getHeader("Authorization")).thenReturn(null);

    filter.doFilterInternal(request, response, chain);

    verify(chain).doFilter(request, response);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }

  @Test
  void doFilterInternalWithInvalidTokenPassesThrough() throws Exception {
    when(request.getDispatcherType()).thenReturn(DispatcherType.REQUEST);
    when(request.getHeader("Authorization")).thenReturn("Bearer invalid.token.here");

    filter.doFilterInternal(request, response, chain);

    verify(chain).doFilter(request, response);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }

  @Test
  void doFilterInternalWithValidTokenSetsAuthentication() throws Exception {
    Models.AppUser user = new Models.AppUser();
    user.userId = "testuser";
    user.active = true;
    user.role = Models.Role.USER;

    String token = jwt.create("testuser", "USER");

    when(request.getDispatcherType()).thenReturn(DispatcherType.REQUEST);
    when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
    when(users.findByUserId("testuser")).thenReturn(user);

    filter.doFilterInternal(request, response, chain);

    verify(chain).doFilter(request, response);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
    assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("testuser");
  }
}
