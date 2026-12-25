package com.example.springsecuritysec2.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController {

	@GetMapping("/myAccount")
	public String getAccountDetails() {
		return "Here are your account details!";
	}

	@PatchMapping("/updateAccount")
	public String changeAccountDetaild(){return "Account details updarted";}
}
