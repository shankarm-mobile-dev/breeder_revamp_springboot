package com.suguna.breeder_revamp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suguna.breeder_revamp.dto.*;
import com.suguna.breeder_revamp.response.ApiResponseList;
import com.suguna.breeder_revamp.service.AuthenticationServiceImpl;
import com.suguna.breeder_revamp.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@RestController
@RequestMapping("/api/auth/")
public class authentication {
    @Autowired
    AuthenticationServiceImpl authService;

    @Autowired
    UserSessionService userSessionService;

    private String getRootErrorMessage(Throwable ex) {
        if (ex == null) {
            return "An unknown error occurred";
        }
        Throwable rootCause = ex;
        while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
            rootCause = rootCause.getCause();
        }
        String message = rootCause.getMessage();
        if (message == null || message.isBlank()) {
            message = ex.getMessage();
        }
        if (message == null || message.isBlank()) {
            message = ex.toString();
        }
        return message;
    }

    @PostMapping("/getUserID")
    public Integer getLogin(@RequestBody String empCode)
    {
        try {
            return authService.getUserId(empCode);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @PostMapping("/getUserType")
    public ResponseDto validateEmployee(@RequestBody UserRequest userRequest)
    {
        ResponseDto loginDto=new ResponseDto();
        try {
            var response= authService.validateEmployee(userRequest.getUserCode());
            if(Objects.equals(response.getUserType(), null))
            {
                loginDto.setMessage(response.getMessage());
                loginDto.setStatusCode(201);
                loginDto.setStatus("Failed");
                loginDto.setResult(response);
                return loginDto;
            }
            else
            {
                loginDto.setMessage(response.getMessage());
                loginDto.setStatusCode(200);
                loginDto.setStatus("Success");
                List<EmployeeValidationResult> resultList = new ArrayList<>();
                resultList.add(response);
                loginDto.setResult(response);
                return loginDto;
            }
        } catch (Exception e) {
            e.printStackTrace();
            loginDto.setStatusCode(500);
            loginDto.setStatus("Failed");
            loginDto.setMessage(getRootErrorMessage(e));
            return loginDto;
        }
    }

    @PostMapping("/getLogin")
    public ManagerLoginDto getLogin(@RequestBody UserRequest userRequest)
    {
        ManagerLoginDto loginDto=new ManagerLoginDto();
        try {
            try {
                ObjectMapper mapper = new ObjectMapper();
                String jsonString = mapper.writeValueAsString(userRequest);
                System.out.println(jsonString); // prints JSON to console
            }
            catch (Exception e)
            {

            }

            //get usertype
            ResponseDto login1Dto=new ResponseDto();
            var response= authService.validateEmployee(userRequest.getUserCode());
            if(Objects.equals(response.getUserType(), null))
            {
                login1Dto.setMessage(response.getMessage());
                login1Dto.setStatusCode(201);
                login1Dto.setStatus("Failed");
                loginDto.setStatusCode(201);
                loginDto.setStatus("Not Success");
                loginDto.setMessage(response.getMessage());
                return loginDto;
            }
            else if(Objects.equals(response.getUserType(), "No"))
            {
                login1Dto.setMessage(response.getMessage());
                login1Dto.setStatusCode(201);
                login1Dto.setStatus("Failed");
                loginDto.setStatusCode(201);
                loginDto.setStatus("Not Success");
                loginDto.setMessage(response.getMessage());
                return loginDto;
            }
            else
            {
                login1Dto.setMessage(response.getMessage());
                login1Dto.setStatusCode(200);
                login1Dto.setStatus("Success");
                List<EmployeeValidationResult> resultList = new ArrayList<>();
                resultList.add(response);
                userRequest.setUserType(response.getUserType());
            }

            if(userRequest.getUserType().equalsIgnoreCase("MANAGER")) {
                if (authService.authenticateManager(userRequest.getUserCode(), userRequest.getPassword())) {
                    loginDto.setStatusCode(200);
                    loginDto.setStatus("Success");
                    loginDto.setMessage("Login Success");
                    loginDto.setUser_details(authService.getManagerDetails(userRequest.getUserCode()));
                    attachSession(loginDto, userRequest);
                    return loginDto;
                } else {
                    loginDto.setStatusCode(200);
                    loginDto.setStatus("Success");
                    loginDto.setMessage("Login Success");
                    loginDto.setUser_details(authService.getManagerDetails(userRequest.getUserCode()));
                    attachSession(loginDto, userRequest);
                }
            }
            else {
                if(authService.getDeviceId(userRequest.getDeviceID()) > 0)
                {
                    ManagerLoginDto.UserDetailsSetResultDto userDetailsSetResultDto=new ManagerLoginDto.UserDetailsSetResultDto();
                    userDetailsSetResultDto=authService.getOthersLoginDetails(userRequest);
                    if(userDetailsSetResultDto.getBranchCode() != null) {
                        loginDto.setStatusCode(200);
                        loginDto.setStatus("Success");
                        loginDto.setMessage("Login Success");
                        loginDto.setUser_details(userDetailsSetResultDto);
                        attachSession(loginDto, userRequest);
                    }
                    else {
                        loginDto.setStatusCode(201);
                        loginDto.setStatus("Not Success");
                        loginDto.setMessage("Login Failed: Password is wrong");
                    }
                    return loginDto;
                }
                else
                {
                    loginDto.setStatusCode(201);
                    loginDto.setStatus("Un Success");
                    loginDto.setMessage("Device is not registered");
                }
            }
            return loginDto;
        } catch (Exception e) {
            e.printStackTrace();
            loginDto.setStatusCode(500);
            loginDto.setStatus("Failed");
            loginDto.setMessage(getRootErrorMessage(e));
            loginDto.setUser_details(null);
            return loginDto;
        }
    }

    @PostMapping("/updateMPIN")
    public ManagerLoginDto getUpdateMPIN(@RequestBody UserRequest userRequest)
    {
        ManagerLoginDto loginDto=new ManagerLoginDto();
        try {
            if(authService.getUserCodeId(userRequest.getUserCode()) > 0)
            {
                String count="0";
                count=authService.update_mpin(userRequest);
                if(count.equals("0"))
                {
                    loginDto.setStatusCode(201);
                    loginDto.setStatus("UnSuccess");
                    loginDto.setMessage("Updated not Success");
                }
                else
                {
                    loginDto.setStatusCode(200);
                    loginDto.setStatus("Success");
                    loginDto.setMessage("Updated Success");
                    var response= authService.validateEmployee(userRequest.getUserCode());
                    if(response.getUserType().equalsIgnoreCase("MANAGER")) {
                        loginDto.setUser_details(authService.getManagerDetails(userRequest.getUserCode()));
                    }
                    else
                    {
                        ManagerLoginDto.UserDetailsSetResultDto userDetailsSetResultDto=new ManagerLoginDto.UserDetailsSetResultDto();
                        userDetailsSetResultDto=authService.getOthersEmpLoginDetails(userRequest);
                        loginDto.setUser_details(userDetailsSetResultDto);
                    }
                }
                attachSession(loginDto, userRequest);
                return loginDto;
            }
            else
            {
                loginDto.setStatusCode(201);
                loginDto.setStatus("Un Success");
                loginDto.setMessage("Updated not Success");
            }
            return loginDto;
        } catch (Exception e) {
            e.printStackTrace();
            loginDto.setStatusCode(500);
            loginDto.setStatus("Failed");
            loginDto.setMessage(getRootErrorMessage(e));
            loginDto.setUser_details(null);
            return loginDto;
        }
    }

    @PostMapping("/checkSession")
    public ResponseEntity<ResponseDto> checkSession(
            @RequestHeader(value = "X-User-Code", required = false) String userCode,
            @RequestHeader(value = "X-Session-Token", required = false) String sessionToken) {
        ResponseDto loginDto = new ResponseDto();
        try {
            if (userSessionService.isValidSession(userCode, sessionToken)) {
                loginDto.setMessage("Session valid");
                loginDto.setStatusCode(200);
                loginDto.setStatus("Success");
                return ResponseEntity.ok(loginDto);
            }
            loginDto.setMessage("You have been logged out because your account was signed in on another device");
            loginDto.setStatusCode(401);
            loginDto.setStatus("SESSION_EXPIRED");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(loginDto);
        } catch (Exception e) {
            e.printStackTrace();
            loginDto.setMessage(getRootErrorMessage(e));
            loginDto.setStatusCode(500);
            loginDto.setStatus("Failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(loginDto);
        }
    }

    @PostMapping("/createOTP")
    public ResponseDto getOTP(@RequestBody UserRequest userRequest)
    {
        ResponseDto loginDto=new ResponseDto();
        try {
            if(authService.getUserCodeId(userRequest.getUserCode()) > 0)
            {
                var response= authService.createOtp(userRequest);
                if(Objects.equals(response.getFlag(), "N"))
                {
                    loginDto.setMessage(response.getMessage());
                    loginDto.setStatusCode(201);
                    loginDto.setStatus("Failed");
                    loginDto.setResult(response);
                }
                else
                {
                    loginDto.setMessage(response.getMessage());
                    loginDto.setStatusCode(200);
                    loginDto.setStatus("Success");
                    List<EmployeeValidationResult> resultList = new ArrayList<>();
                    resultList.add(response);
                    loginDto.setResult(response);
                }
                return loginDto;
            }
            else
            {
                loginDto.setStatusCode(201);
                loginDto.setStatus("Un Success");
                loginDto.setMessage("Updated not Success");
            }
            return loginDto;
        } catch (Exception e) {
            e.printStackTrace();
            loginDto.setStatusCode(500);
            loginDto.setStatus("Failed");
            loginDto.setMessage(getRootErrorMessage(e));
            return loginDto;
        }
    }

    @PostMapping("/updatePassword")
    public ResponseDto updatePassword(@RequestBody UserRequest userRequest)
    {
        ResponseDto loginDto=new ResponseDto();
        try {
            if(authService.getUserCodeId(userRequest.getUserCode()) > 0)
            {
                var response= authService.updatePassword(userRequest);
                if(Objects.equals(response.getFlag(), "N"))
                {
                    loginDto.setMessage(response.getMessage());
                    loginDto.setStatusCode(201);
                    loginDto.setStatus("Failed");
                    loginDto.setResult(response);
                }
                else
                {
                    loginDto.setMessage(response.getMessage());
                    loginDto.setStatusCode(200);
                    loginDto.setStatus("Success");
                    List<EmployeeValidationResult> resultList = new ArrayList<>();
                    resultList.add(response);
                    loginDto.setResult(response);
                }
                return loginDto;
            }
            else
            {
                loginDto.setStatusCode(201);
                loginDto.setStatus("Un Success");
                loginDto.setMessage(responseMessageOrFallback("Updated not Success"));
            }
            return loginDto;
        } catch (Exception e) {
            e.printStackTrace();
            loginDto.setStatusCode(500);
            loginDto.setStatus("Failed");
            loginDto.setMessage(getRootErrorMessage(e));
            return loginDto;
        }
    }

    private String responseMessageOrFallback(String fallback) {
        return fallback;
    }

    @PostMapping("/createLogin")
    public ResponseDto createLogin(@RequestBody UserRequest userRequest)
    {
        ResponseDto loginDto=new ResponseDto();
        try {
            var response= authService.createLogin(userRequest);
            if(Objects.equals(response.getFlag(), "N"))
            {
                loginDto.setMessage(response.getMessage());
                loginDto.setStatusCode(201);
                loginDto.setStatus("Failed");
                loginDto.setResult(response);
            }
            else
            {
                loginDto.setMessage(response.getMessage());
                loginDto.setStatusCode(200);
                loginDto.setStatus("Success");
                List<EmployeeValidationResult> resultList = new ArrayList<>();
                resultList.add(response);
                loginDto.setResult(response);
            }
            return loginDto;
        } catch (Exception e) {
            e.printStackTrace();
            loginDto.setStatusCode(500);
            loginDto.setStatus("Failed");
            loginDto.setMessage(getRootErrorMessage(e));
            return loginDto;
        }
    }

    @PostMapping("/createSupervisorLogin")
    public ResponseDto createSupervisorLogin(@RequestBody SupervisorRequest userRequest)
    {
        ResponseDto loginDto=new ResponseDto();
        try {
            var response= authService.createSupervisorLogin(userRequest);
            if(Objects.equals(response.getFlag(), "N"))
            {
                loginDto.setMessage(response.getMessage());
                loginDto.setStatusCode(201);
                loginDto.setStatus("Failed");
                loginDto.setResult(response);
            }
            else
            {
                loginDto.setMessage(response.getMessage());
                loginDto.setStatusCode(200);
                loginDto.setStatus("Success");
                List<EmployeeValidationResult> resultList = new ArrayList<>();
                resultList.add(response);
                loginDto.setResult(response);
            }
            return loginDto;
        } catch (Exception e) {
            e.printStackTrace();
            loginDto.setStatusCode(500);
            loginDto.setStatus("Failed");
            loginDto.setMessage(getRootErrorMessage(e));
            return loginDto;
        }
    }

    @GetMapping("/supervisorEmail/{email}")
    public ResponseDto getShedReadyQuestion(@PathVariable String email){
        ResponseDto loginDto=new ResponseDto();
        try {
            loginDto.setMessage("Success");
            loginDto.setStatusCode(200);
            loginDto.setStatus("Ok");
            loginDto.setResult(authService.get_supervisor_email(email));
            return loginDto;
        } catch (Exception e) {
            e.printStackTrace();
            loginDto.setStatusCode(500);
            loginDto.setStatus("Failed");
            loginDto.setMessage(getRootErrorMessage(e));
            return loginDto;
        }
    }

    private void attachSession(ManagerLoginDto loginDto, UserRequest userRequest) {
        if (loginDto.getStatusCode() == 200 && loginDto.getUser_details() != null && userRequest.getUserCode() != null) {
            try {
                String sessionToken = userSessionService.createOrReplaceSession(userRequest.getUserCode(), userRequest.getDeviceID());
                loginDto.getUser_details().setSessionToken(sessionToken);
            } catch (Exception e) {
                e.printStackTrace();
                loginDto.setStatusCode(500);
                loginDto.setStatus("Failed");
                loginDto.setMessage(getRootErrorMessage(e));
                loginDto.setUser_details(null);
            }
        }
    }
}
