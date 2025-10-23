package com.telegram.tgcoffee.proxy;

import com.telegram.tgcoffee.entity.UserState;
import com.telegram.tgcoffee.repository.UserRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.generics.TelegramBot;

@Aspect
@Component
@Order(10)
public class UserCreation {
    private final UserRepository userRepository;
    private final TelegramBot telegramBot;

    @Autowired
    public UserCreation(UserRepository userRepository, TelegramBot telegramBot) {
        this.userRepository = userRepository;
        this.telegramBot = telegramBot;
    }




    @Pointcut("execution(* com.telegram.tgcoffee.dispatcher.UpdateDispatcher.distribute(..))")
    public void distributeMethodPointcut(){}

    @Around("distributeMethodPointcut()")
    public Object distributeMethodAdvice(ProceedingJoinPoint joinPoint)  throws Throwable{
        Update update = (Update) joinPoint.getArgs()[0];
        User telegramUser;
        if(update.hasMessage()){
            telegramUser = update.getMessage().getFrom();

        }else if(update.hasCallbackQuery()){
            telegramUser = update.getCallbackQuery().getFrom();
        }else{
            return joinPoint.proceed();
        }
        if(userRepository.existsById(telegramUser.getId())){
            return joinPoint.proceed();
        }
        com.telegram.tgcoffee.entity.User newUser =
                com.telegram.tgcoffee.entity.User.builder()
                        .chatId(telegramUser.getId())
                        .firstName(telegramUser.getFirstName())
                        .username(telegramUser.getUserName())
                        .userState(UserState.NONE)

                        .build();
        userRepository.save(newUser);
        return joinPoint.proceed();
    }
}
