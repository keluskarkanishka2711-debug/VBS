package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.Logindto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @PostMapping("register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Successfully Registered";
    }
    @PostMapping("/login")
    public String login(@RequestBody Logindto u)
    {
        User user=userRepo.findByUsername(u.getUsername());
        if(user==null)
        {
            return "User not found!";
        }
        if(!u.getPassword().equals(user.getPassword()))
        {
            return "Password Incorrect";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "Role Incorrect";
        }
        return String.valueOf(user.getId());
    }
    @GetMapping("get-details/{id}")
    public DisplayDto display(@PathVariable int id)
    {
        User user=userRepo.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto=new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }
    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User does not exist"));
        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if(user.getName().equals(obj.getValue())) return "Same name not allowed";
            user.setName(obj.getValue());
        }
        if(obj.getKey().equalsIgnoreCase("password"))
        {
            if(user.getPassword().equals(obj.getValue())) return "Same password not allowed";
            user.setPassword(obj.getValue());
        }
        if(obj.getKey().equalsIgnoreCase("email"))
        {
            if(user.getEmail().equals(obj.getValue())) return "Same email not allowed";
            User user2=userRepo.findByEmail(obj.getValue());
            if(user2!=null)
            {
                return "Email already exists";
            }
            user.setEmail(obj.getValue());
        }
        userRepo.save(user);
        return "Updated successfully";
    }
    @PostMapping("/add/{adminId}")
    public String add(@RequestBody User user,@PathVariable int adminId)
    {
        History h1=new History();
        h1.setDescription("Admin "+adminId+" created user "+user.getUsername());
        historyRepo.save(h1);
        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs " + user.getBalance() + " deposited succesfully");
        t.setUserId(user.getId());
        transactionRepo.save(t);




        return "Saved successfully";
    }
    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy,@RequestParam String order)
    {
        Sort sort;
       if(order.equalsIgnoreCase("desc"))
       {
           sort=Sort.by(sortBy).descending();
       }
       else
       {
           sort=Sort.by(sortBy).ascending();
       }
        return userRepo.findAllByRole("customer",sort);
    }
    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword)
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }
    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public String delete(@PathVariable int userId,@PathVariable int adminId)
    {
        User user=userRepo.findById(userId).orElseThrow(()->new RuntimeException("User not found"));
        if(user.getBalance()>0)
        {
            return "Please empty account to delete";
        }
        History h1=new History();
        h1.setDescription("Admin "+adminId+" deleted user "+userId);
        historyRepo.save(h1);
        userRepo.delete(user);
        return "Deleted successfully";
    }
    @GetMapping("/histories")
    public List<History> history()
    {
        return historyRepo.findAll();
    }


}
