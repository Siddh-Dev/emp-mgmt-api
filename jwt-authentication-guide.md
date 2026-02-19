# 🔐 JWT Authentication in Spring Boot - Complete Guide

## Table of Contents
1. [What is JWT?](#what-is-jwt)
2. [JWT Authentication Flow](#jwt-authentication-flow)
3. [Implementation - Class by Class](#implementation---class-by-class)
4. [Complete Code Examples](#complete-code-examples)
5. [Testing the Flow](#testing-the-flow)

---

## What is JWT?

**JWT (JSON Web Token)** is a compact, URL-safe token format used for securely transmitting information between parties. It consists of three parts:

```
Header.Payload.Signature
```

### Example JWT Token:
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyMTIzIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
```

### JWT Structure:

#### 1. **Header** (Base64 encoded)
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

#### 2. **Payload** (Base64 encoded) - Contains Claims
```json
{
  "sub": "user123",           // Subject (user ID)
  "name": "John Doe",
  "iat": 1516239022,          // Issued At
  "exp": 1516242622           // Expiration Time
}
```

#### 3. **Signature** (Hashed)
```
HMACSHA256(
  base64UrlEncode(header) + "." +
  base64UrlEncode(payload),
  secret_key
)
```

---

## JWT Authentication Flow

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         JWT AUTHENTICATION FLOW                          │
└─────────────────────────────────────────────────────────────────────────┘

STEP 1: USER LOGIN (Token Generation)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                                                    
Client                    AuthController           UserDetailsService        JwtUtil
  │                             │                         │                    │
  │  POST /auth/login           │                         │                    │
  │  {username, password}       │                         │                    │
  ├────────────────────────────>│                         │                    │
  │                             │                         │                    │
  │                             │  loadUserByUsername()   │                    │
  │                             ├────────────────────────>│                    │
  │                             │                         │                    │
  │                             │  Return UserDetails     │                    │
  │                             │<────────────────────────┤                    │
  │                             │                         │                    │
  │                             │  Validate Password      │                    │
  │                             │  (AuthenticationManager)│                    │
  │                             │                         │                    │
  │                             │                   generateToken(username)    │
  │                             ├────────────────────────────────────────────>│
  │                             │                         │                    │
  │                             │                         │  Create JWT Token  │
  │                             │                         │  with Claims       │
  │                             │                         │  Sign with Secret  │
  │                             │                         │                    │
  │                             │           Return JWT Token                   │
  │                             │<────────────────────────────────────────────┤
  │                             │                         │                    │
  │  200 OK                     │                         │                    │
  │  {"token": "eyJhbG..."}     │                         │                    │
  │<────────────────────────────┤                         │                    │
  │                             │                         │                    │


STEP 2: ACCESSING PROTECTED RESOURCES (Token Validation)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Client              JwtAuthFilter          JwtUtil          UserDetailsService    Controller
  │                       │                    │                    │                 │
  │  GET /api/v1/...      │                    │                    │                 │
  │  Header:              │                    │                    │                 │
  │  Authorization:       │                    │                    │                 │
  │  Bearer eyJhbG...     │                    │                    │                 │
  ├──────────────────────>│                    │                    │                 │
  │                       │                    │                    │                 │
  │                       │  Extract Token     │                    │                 │
  │                       │  from Header       │                    │                 │
  │                       │                    │                    │                 │
  │                       │  extractUsername() │                    │                 │
  │                       ├───────────────────>│                    │                 │
  │                       │                    │                    │                 │
  │                       │  Parse JWT         │                    │                 │
  │                       │  Return username   │                    │                 │
  │                       │<───────────────────┤                    │                 │
  │                       │                    │                    │                 │
  │                       │  loadUserByUsername(username)           │                 │
  │                       ├────────────────────────────────────────>│                 │
  │                       │                    │                    │                 │
  │                       │            Return UserDetails           │                 │
  │                       │<────────────────────────────────────────┤                 │
  │                       │                    │                    │                 │
  │                       │  validateToken(token, userDetails)      │                 │
  │                       ├───────────────────>│                    │                 │
  │                       │                    │                    │                 │
  │                       │  Check:            │                    │                 │
  │                       │  1. Username match │                    │                 │
  │                       │  2. Token not expired                   │                 │
  │                       │  3. Signature valid│                    │                 │
  │                       │                    │                    │                 │
  │                       │  Return true       │                    │                 │
  │                       │<───────────────────┤                    │                 │
  │                       │                    │                    │                 │
  │                       │  Set Authentication in SecurityContext  │                 │
  │                       │  (User is now authenticated)            │                 │
  │                       │                    │                    │                 │
  │                       │  Continue filter chain ─────────────────────────────────>│
  │                       │                    │                    │                 │
  │                       │                    │                    │   Process Request
  │                       │                    │                    │                 │
  │  200 OK               │                    │                    │                 │
  │  Response Data        │<──────────────────────────────────────────────────────────┤
  │<──────────────────────┤                    │                    │                 │
  │                       │                    │                    │                 │
```

---

## Implementation - Class by Class

### 📦 **Dependencies Required (pom.xml)**

```xml
<!-- JWT Library -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>

<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

---

## Class 1: **JwtUtil** (Token Generator & Validator)

**Purpose:** Core JWT operations - generate, parse, validate tokens

**Location:** `com.creditcard.instalment.security.JwtUtil`

### Key Responsibilities:
1. ✅ **Generate JWT Token** from username
2. ✅ **Extract Username** from token
3. ✅ **Extract Expiration Date** from token
4. ✅ **Validate Token** (signature, expiration, username match)

### Code Walkthrough:

```java
@Component
public class JwtUtil {

    // SECRET KEY - Used to sign and verify JWT tokens
    // In production: Store in environment variable or vault
    private final String SECRET_KEY = "mySecretKey12345..."; // Min 256 bits for HS256
    
    // Token validity: 10 hours
    private final long JWT_TOKEN_VALIDITY = 10 * 60 * 60 * 1000;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // STEP 1: GENERATE TOKEN
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    /**
     * Generate JWT token for a given username
     * 
     * Flow:
     * 1. Create claims (empty map or add custom claims)
     * 2. Set subject (username)
     * 3. Set issued date (now)
     * 4. Set expiration (now + 10 hours)
     * 5. Sign with HMAC-SHA256 and secret key
     * 6. Compact to string
     */
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        // You can add custom claims here:
        // claims.put("role", "ADMIN");
        // claims.put("email", "user@example.com");
        
        return createToken(claims, username);
    }
    
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)                    // Custom claims
                .setSubject(subject)                  // Username (main identifier)
                .setIssuedAt(new Date())              // Token creation time
                .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)  // Sign token
                .compact();                           // Build final token string
    }
    
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // STEP 2: EXTRACT INFORMATION FROM TOKEN
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    /**
     * Extract username from token
     * 
     * Flow:
     * 1. Parse token using secret key
     * 2. Extract claims
     * 3. Return subject (username)
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    /**
     * Extract expiration date from token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    /**
     * Generic method to extract any claim from token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Parse token and extract all claims
     * 
     * This verifies:
     * - Token signature is valid
     * - Token structure is correct
     * 
     * Throws exception if token is invalid/expired
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // STEP 3: VALIDATE TOKEN
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    /**
     * Check if token is expired
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    /**
     * Validate token against user details
     * 
     * Checks:
     * 1. Username in token matches UserDetails username
     * 2. Token is not expired
     * 3. Token signature is valid (already checked in extractUsername)
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
```

### 🔑 Key Concepts:

| Method | Purpose | Returns |
|--------|---------|---------|
| `generateToken(username)` | Creates JWT token | String (JWT) |
| `extractUsername(token)` | Gets username from token | String |
| `extractExpiration(token)` | Gets expiry date | Date |
| `validateToken(token, userDetails)` | Checks if token is valid | Boolean |

---

## Class 2: **JwtAuthenticationFilter** (Intercepts Every Request)

**Purpose:** Filter that runs on EVERY incoming HTTP request to validate JWT tokens

**Location:** `com.creditcard.instalment.security.JwtAuthenticationFilter`

### Position in Filter Chain:
```
Client Request
    ↓
[JwtAuthenticationFilter]  ← We are here (runs BEFORE security checks)
    ↓
[Spring Security Filters]
    ↓
Controller
```

### Key Responsibilities:
1. ✅ Extract JWT token from `Authorization` header
2. ✅ Validate token using `JwtUtil`
3. ✅ Load user details from database
4. ✅ Set authentication in `SecurityContext` if valid
5. ✅ Allow request to proceed to controller

### Code Walkthrough:

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * This method runs ONCE per request (before controller)
     * 
     * Flow:
     * 1. Extract token from Authorization header
     * 2. Extract username from token
     * 3. If username exists and user not already authenticated:
     *    a. Load user from database
     *    b. Validate token
     *    c. Set authentication in SecurityContext
     * 4. Continue to next filter/controller
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        // STEP 1: Extract JWT token from Authorization header
        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        
        final String authorizationHeader = request.getHeader("Authorization");
        
        String username = null;
        String jwtToken = null;
        
        // Expected format: "Bearer <token>"
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwtToken = authorizationHeader.substring(7);  // Remove "Bearer " prefix
            
            try {
                username = jwtUtil.extractUsername(jwtToken);
            } catch (Exception e) {
                // Token is invalid/malformed/expired
                logger.error("JWT token extraction failed: " + e.getMessage());
            }
        }

        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        // STEP 2: Validate token and set authentication
        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        
        // If username extracted AND user is not already authenticated
        if (username != null 
            && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // Load user details from database
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            // Validate token
            if (jwtUtil.validateToken(jwtToken, userDetails)) {
                
                // Create authentication object
                UsernamePasswordAuthenticationToken authToken = 
                    new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                    );
                
                // Add request details
                authToken.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
                );
                
                // Set authentication in SecurityContext
                // Now Spring Security knows this user is authenticated!
                SecurityContextHolder.getContext().setAuthentication(authToken);
                
                logger.info("User '" + username + "' authenticated successfully");
            }
        }

        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        // STEP 3: Continue to next filter/controller
        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        
        filterChain.doFilter(request, response);
    }
}
```

### 🔍 What Happens in Each Scenario?

| Scenario | Filter Action | Result |
|----------|--------------|--------|
| ✅ Valid token | Sets authentication in SecurityContext | Request proceeds to controller |
| ❌ No token | Does nothing | Spring Security blocks (401 Unauthorized) |
| ❌ Invalid token | Logs error, does nothing | Spring Security blocks (401 Unauthorized) |
| ❌ Expired token | Exception in `extractUsername()` | Spring Security blocks (401 Unauthorized) |

---

## Class 3: **SecurityConfig** (Spring Security Configuration)

**Purpose:** Configure Spring Security to use JWT authentication

**Location:** `com.creditcard.instalment.config.SecurityConfig`

### Key Responsibilities:
1. ✅ Disable session management (JWT is stateless)
2. ✅ Configure which endpoints require authentication
3. ✅ Add JWT filter to filter chain
4. ✅ Configure authentication manager

### Code Walkthrough:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;
    
    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * Configure HTTP security
     * 
     * Flow:
     * 1. Disable CSRF (not needed for stateless JWT)
     * 2. Configure authorization rules
     * 3. Set session management to STATELESS
     * 4. Add JWT filter before Spring Security's authentication filter
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            // STEP 1: Disable CSRF (not needed for JWT/REST APIs)
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            .csrf(csrf -> csrf.disable())
            
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            // STEP 2: Configure which endpoints need authentication
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            .authorizeHttpRequests(auth -> auth
                // Public endpoints (no authentication needed)
                .requestMatchers("/auth/**").permitAll()           // Login/Register
                .requestMatchers("/actuator/**").permitAll()       // Health checks
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            // STEP 3: Disable sessions (JWT is stateless)
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            // STEP 4: Add JWT filter BEFORE Spring Security's filter
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }

    /**
     * Password encoder bean
     * BCrypt is industry standard for hashing passwords
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Authentication manager bean
     * Used for authenticating user credentials during login
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Configure DaoAuthenticationProvider
     * Links UserDetailsService with PasswordEncoder
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
}
```

### 🔐 Filter Chain Order:

```
Request
  ↓
[JwtAuthenticationFilter]           ← Runs FIRST (validates JWT)
  ↓
[UsernamePasswordAuthenticationFilter]
  ↓
[FilterSecurityInterceptor]         ← Checks if user has required roles
  ↓
Controller
```

---

## Class 4: **CustomUserDetailsService** (Load User from Database)

**Purpose:** Load user data from database for Spring Security

**Location:** `com.creditcard.instalment.service.CustomUserDetailsService`

### Key Responsibilities:
1. ✅ Load user from database by username
2. ✅ Convert database user to Spring Security's `UserDetails`
3. ✅ Used by both login and JWT filter

### Code Walkthrough:

```java
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;  // JPA repository

    /**
     * Load user by username from database
     * 
     * Called in two scenarios:
     * 1. During login (AuthenticationManager calls this)
     * 2. During JWT validation (JwtAuthenticationFilter calls this)
     * 
     * Flow:
     * 1. Query database for user by username
     * 2. If not found, throw exception
     * 3. Convert User entity to UserDetails object
     * 4. Return UserDetails (contains username, password, authorities)
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        
        // Query database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> 
                    new UsernameNotFoundException("User not found: " + username)
                );
        
        // Convert to Spring Security UserDetails
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())  // Should be BCrypt hashed
                .authorities(getAuthorities(user.getRoles()))  // Convert roles
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
    
    /**
     * Convert roles to Spring Security authorities
     */
    private Collection<? extends GrantedAuthority> getAuthorities(Set<String> roles) {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
    }
}
```

### 🗄️ Database User Entity Example:

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String username;
    private String password;  // BCrypt hashed: $2a$10$...
    
    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> roles = new HashSet<>();  // ["USER", "ADMIN"]
}
```

---

## Class 5: **AuthController** (Login Endpoint)

**Purpose:** Handle user authentication and JWT token generation

**Location:** `com.creditcard.instalment.controller.AuthController`

### Key Responsibilities:
1. ✅ Accept login credentials (username/password)
2. ✅ Authenticate user using Spring Security
3. ✅ Generate JWT token on successful authentication
4. ✅ Return token to client

### Code Walkthrough:

```java
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * POST /auth/login
     * 
     * Request Body:
     * {
     *   "username": "john.doe",
     *   "password": "myPassword123"
     * }
     * 
     * Response:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "username": "john.doe",
     *   "expiresIn": 36000000
     * }
     * 
     * Flow:
     * 1. Receive username + password
     * 2. Authenticate using AuthenticationManager
     *    - Internally calls UserDetailsService.loadUserByUsername()
     *    - Compares passwords using BCrypt
     * 3. If successful, generate JWT token
     * 4. Return token to client
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        
        try {
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            // STEP 1: Authenticate user credentials
            // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    authRequest.getUsername(),
                    authRequest.getPassword()
                )
            );
            // If authentication fails, exception is thrown here
            
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        // STEP 2: Load user details (for additional info if needed)
        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        final UserDetails userDetails = userDetailsService.loadUserByUsername(
            authRequest.getUsername()
        );

        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        // STEP 3: Generate JWT token
        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        final String jwt = jwtUtil.generateToken(userDetails.getUsername());

        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        // STEP 4: Return token to client
        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        return ResponseEntity.ok(new AuthResponse(
            jwt,
            userDetails.getUsername(),
            10 * 60 * 60 * 1000  // 10 hours in milliseconds
        ));
    }
}
```

### 📦 Request/Response DTOs:

```java
// Request DTO
public class AuthRequest {
    private String username;
    private String password;
    // Getters, setters, constructors
}

// Response DTO
public class AuthResponse {
    private String token;
    private String username;
    private Long expiresIn;  // Milliseconds
    // Getters, setters, constructors
}
```

---

## Complete Flow Summary

### 🔵 **Phase 1: User Login (Token Generation)**

```
POST /auth/login
{
  "username": "john.doe",
  "password": "myPassword123"
}

        ↓

AuthController
  → authenticationManager.authenticate()
  → UserDetailsService.loadUserByUsername("john.doe")
  → Compare passwords using BCrypt
  → ✅ Authentication successful
  → JwtUtil.generateToken("john.doe")
  → Return JWT token

        ↓

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huLmRvZSIsImlhdCI6MTcwOTEyMzQ1NiwiZXhwIjoxNzA5MTU5NDU2fQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c",
  "username": "john.doe",
  "expiresIn": 36000000
}
```

### 🟢 **Phase 2: Accessing Protected Endpoint (Token Validation)**

```
GET /api/v1/instalment/eligible-transactions
Headers:
  Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

        ↓

JwtAuthenticationFilter (intercepts request)
  → Extract token from Authorization header
  → JwtUtil.extractUsername(token) → "john.doe"
  → UserDetailsService.loadUserByUsername("john.doe")
  → JwtUtil.validateToken(token, userDetails)
    ✓ Username matches
    ✓ Token not expired
    ✓ Signature valid
  → Set authentication in SecurityContext
  → Continue to controller

        ↓

InstalmentController.getEligibleTransactions()
  → Spring Security allows access (user is authenticated)
  → Process request
  → Return response

        ↓

Response:
{
  "eligibleTransactions": [...]
}
```

---

## Key Security Concepts

### 1️⃣ **Why is JWT Stateless?**

Traditional Session-Based Auth:
```
Client Login → Server creates session → Store session in memory/Redis
Client Request → Server looks up session ID → Validate

❌ Problem: Server must store session data (not scalable)
```

JWT-Based Auth:
```
Client Login → Server generates JWT (no storage)
Client Request → Server validates JWT signature (no database lookup)

✅ Benefit: Server is stateless, horizontally scalable
```

### 2️⃣ **Why Store Token on Client Side?**

After login:
```
Browser/Mobile App:
  - Store token in: localStorage, sessionStorage, or secure cookie
  - Include in every request: Authorization: Bearer <token>
```

### 3️⃣ **Security Best Practices**

| Aspect | Best Practice |
|--------|--------------|
| **Secret Key** | Use strong key (min 256 bits), store in environment variable |
| **Token Expiry** | Short-lived (1-24 hours), use refresh tokens for long sessions |
| **HTTPS** | Always use HTTPS in production to prevent token interception |
| **Storage** | Web: httpOnly cookies (XSS protection), Mobile: secure keychain |
| **Password** | Always hash with BCrypt (never plain text) |

---

## Testing the Implementation

### 1️⃣ **Register/Create User** (if registration endpoint exists)

```bash
POST http://localhost:8080/auth/register
Content-Type: application/json

{
  "username": "john.doe",
  "password": "myPassword123",
  "email": "john@example.com"
}
```

### 2️⃣ **Login and Get Token**

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "password": "myPassword123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huLmRvZSIsImlhdCI6MTcwOTEyMzQ1NiwiZXhwIjoxNzA5MTU5NDU2fQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c",
  "username": "john.doe",
  "expiresIn": 36000000
}
```

### 3️⃣ **Access Protected Endpoint with Token**

```bash
curl -X GET http://localhost:8080/api/v1/instalment/eligible-transactions \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**✅ Success Response:**
```json
{
  "eligibleTransactions": [
    {
      "merchantName": "Amazon India",
      "transactionDate": "2026-02-10",
      "amount": 24999.0
    }
  ]
}
```

### 4️⃣ **Test Without Token (Should Fail)**

```bash
curl -X GET http://localhost:8080/api/v1/instalment/eligible-transactions
```

**❌ Error Response: 401 Unauthorized**

---

## Common Errors and Solutions

| Error | Cause | Solution |
|-------|-------|----------|
| `401 Unauthorized` | Missing/invalid token | Include valid token in Authorization header |
| `403 Forbidden` | Valid token but insufficient permissions | Check user roles/authorities |
| `SignatureException` | Token signature verification failed | Token tampered or wrong secret key |
| `ExpiredJwtException` | Token expired | Generate new token via login |
| `MalformedJwtException` | Invalid token format | Ensure "Bearer " prefix and valid JWT format |

---

## Conclusion

### 🎯 **Flow Recap:**

1. **User logs in** → `AuthController` validates credentials
2. **Token generated** → `JwtUtil` creates signed JWT
3. **Client stores token** → localStorage/cookie
4. **Client makes request** → Includes token in Authorization header
5. **Filter intercepts** → `JwtAuthenticationFilter` validates token
6. **Authentication set** → Spring Security allows access
7. **Controller executes** → Returns protected data

### 📚 **Key Classes:**

| Class | Responsibility |
|-------|---------------|
| `JwtUtil` | Generate, parse, validate JWT tokens |
| `JwtAuthenticationFilter` | Intercept requests, validate tokens, set authentication |
| `SecurityConfig` | Configure Spring Security, add JWT filter |
| `CustomUserDetailsService` | Load user from database |
| `AuthController` | Handle login, return JWT token |

---

**🔐 JWT Authentication = Stateless, Scalable, Secure REST API Authentication!**
