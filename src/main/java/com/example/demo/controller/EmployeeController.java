package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.Employee;
import com.example.demo.service.EmployeeService;

@Controller
public class EmployeeController {
	// to inject value from service layer which fetch data from database
	@Autowired
	private EmployeeService employeeService;

	// display list of employee
	@GetMapping("/")
	public String viewHomePage(Model model) {
		// from this method we call the paginated method
		return findPaginated(1, "firstname","asc", model);
	}

	// from service layer to controller the req url is matched the request comes
	// from index page from add employee button
	@GetMapping("/showNewEmployeeForm")
	public String showNewEmployeeForm(Model model) {
		// create model attribute to bind form data
		Employee employee = new Employee();
		model.addAttribute("employee", employee);
		// the req html page form new employee
		return "new_employee";
	}

	// so for a particular request a method handler is defined in the controller
	@PostMapping("/saveEmployee")
	// so all the from data will b binded to employee object
	public String saveEmployee(@ModelAttribute("employee") Employee employee) {
		// save employee to database
		employeeService.svaeEmployee(employee);
		return "redirect:/";
	}

	// we need to bind the id from index page with the request
	@GetMapping("/showFormForUpdate/{id}")
	public String showFormForUpdate(@PathVariable(value = "id") long id, Model model) {
		// get employee from the service
		Employee employee = employeeService.getEmployeeById(id);
		// set employee as a model attribute to pre-populate the from
		model.addAttribute("employee", employee);
		// so whenever for first when this webpage will be loaded then by getter methods
		// the fiield will be populated
		return "update_employee";
	}

	@GetMapping("/deleteEmployee/{id}")
	public String deleteEmployee(@PathVariable(value = "id") long id) {
		// call delete employee method from service
		this.employeeService.deleteEmployeeById(id);
		return "redirect:/";

	}// /page/1?sortField=name&sortDir=asc

	@GetMapping("/page/{pageNo}")
	public String findPaginated(@PathVariable(value = "pageNo") int pageNo, @RequestParam("sortField") String sortField,
			@RequestParam("sortDir") String sortDir, Model model) {
		int pageSize = 5;// here we have hardcoded the no of rows in the page
		Page<Employee> page = employeeService.findPaginated(pageNo, pageSize, sortField, sortDir);
		List<Employee> listEmployees = page.getContent();
		// pasing to thymleaf using model
		model.addAttribute("currentPage", pageNo);
		model.addAttribute("totalPages", page.getTotalPages());
		model.addAttribute("totalItems", page.getTotalElements());

		model.addAttribute("sortField", sortField);
		model.addAttribute("sortDir", sortDir);
		model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

		model.addAttribute("listEmployees", listEmployees);
		return "index";

	}
}
