package com.vbs.demo.controller;

import com.vbs.demo.DTO.TransactionDTO;
import com.vbs.demo.DTO.TransferDTO;
import com.vbs.demo.DTO.UpdateDTO;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionController
{
    @Autowired
    UserRepo userRepo;

    @Autowired
    TransactionRepo transactionRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDTO obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("Not Found"));
        double newBalance = obj.getAmount() + user.getBalance();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transaction t = new Transaction();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs" +obj.getAmount()+ " Deposit Successful");
        t.setUserId(obj.getId());


        transactionRepo.save(t);

        return "Deposit Succesful";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDTO obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("Not Found"));
        double newBalance =  user.getBalance() - obj.getAmount();
        if(newBalance <0)
        {
            return "Balance Not Sufficient";
        }
        user.setBalance(newBalance);
        userRepo.save(user);

        Transaction t = new Transaction();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs" +obj.getAmount()+ " Withdrawal Successful");
        t.setUserId(obj.getId());


        transactionRepo.save(t);

        return "Withdrawal Succesful";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDTO obj)
    {
        User sender = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("Not Found"));
        User rec  = userRepo.findByUsername(obj.getUsername());

        if(rec == null)
        {
            return "Username not found";
        }
        if(obj.getAmount()<1)
        {
            return "Invalid Amount";
        }
        if(sender.getId() == rec.getId())
        {
            return "Self transfer not allowed";
        }
        double sbalance = sender.getBalance() - obj.getAmount();
        double rbalance = rec.getBalance() + obj.getAmount();
        if(sbalance <0)
        {
            return "Insufficient Balance";
        }
        sender.setBalance(sbalance);
        rec.setBalance(rbalance);

        userRepo.save(sender);
        userRepo.save(rec);

        Transaction t1 = new Transaction();
        Transaction t2 = new Transaction();

        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sbalance);
        t1.setDescription("Rs" +obj.getAmount()+ " Sent to user "+obj.getUsername());
        t1.setUserId(obj.getId());

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rbalance);
        t2.setDescription("Rs" +obj.getAmount()+ " received from user "+ sender.getUsername());
        t2.setUserId(rec.getId());

        transactionRepo.save(t1);
        transactionRepo.save(t2);


        return "Transfer Successfully";
    }

    @GetMapping("/passbook/{id}")
    public List<Transaction> getPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }


    @PostMapping("/update")
    public String update(@RequestBody UpdateDTO obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("Does not exist"));
        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if(obj.getValue().equals(user.getName())) return "Cannot be same";
            user.setName(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase("password"))
        {
            if(obj.getValue().equals(user.getPassword())) return "Cannot be same";
            user.setPassword(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase("email"))
        {
            if(obj.getValue().equals(user.getEmail())) return "Cannot be same";
            User user2 = userRepo.findByEmail(obj.getValue());
            if(user2 != null)
            {
                return "Email already exists";
            }

            user.setEmail(obj.getValue());
        }
        else
        {
            return "Invalid Key";
        }

        userRepo.save(user);
        return "Updated Successfully";

    }

}
