package org.example.Grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.apache.catalina.User;
import org.example.Service.UserService;
import org.example.Users;
import user.CheckUserGrpc;
import user.UserIdRequestGrpc;
import user.UserIdResponseGrpc;
import user.UserServiceGrpc;

@GrpcService
@RequiredArgsConstructor
public class UserServerService extends UserServiceGrpc.UserServiceImplBase{
    private final UserService userService;
    @Override
    public void getUser(UserIdRequestGrpc userIdRequestGrpc, StreamObserver<UserIdResponseGrpc> responseGrpcStreamObserver){
        Users user =  userService.getUserByEmail(userIdRequestGrpc.getEmail());
        String address = "no address";
        if(user.getAddress() != null){
            address = user.getAddress();
        }
        if (user != null){
            UserIdResponseGrpc userIdResponseGrpc = UserIdResponseGrpc.newBuilder().setId(String.valueOf(user.getId()))
                    .setAddress(address).build();
            responseGrpcStreamObserver.onNext(userIdResponseGrpc);
            responseGrpcStreamObserver.onCompleted();
        }else{
            responseGrpcStreamObserver.onError(Status.NOT_FOUND
                    .withDescription("User with email" + userIdRequestGrpc.getEmail() + "not found")
                    .asRuntimeException());
        }
    }

    @Override
    public void getUserOrCreateNew(UserIdRequestGrpc userIdRequestGrpc, StreamObserver<CheckUserGrpc> responseGrpcStreamObserver){
        try {
            Users user =  userService.getUserByEmail(userIdRequestGrpc.getEmail());
        }catch (EntityNotFoundException e){
            Users newUser = new Users();
            newUser.setEmail(userIdRequestGrpc.getEmail());
            newUser.setPassword("oauthUser");
            newUser.setRoles("ROLE_USER");
            Users createdUser =  userService.createUser(newUser);
            if(createdUser != null){
                responseGrpcStreamObserver.onNext(CheckUserGrpc.newBuilder().setResult("created").build());
                responseGrpcStreamObserver.onCompleted();
            }
            responseGrpcStreamObserver.onError(Status.INTERNAL
                    .withDescription("error")
                    .asRuntimeException());
        }

        responseGrpcStreamObserver.onNext(CheckUserGrpc.newBuilder().setResult("existed").build());
        responseGrpcStreamObserver.onCompleted();
    }
}
