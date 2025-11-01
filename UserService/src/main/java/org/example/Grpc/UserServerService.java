package org.example.Grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.Service.UserService;
import org.example.Users;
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
}
