package org.example.Grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import user.CheckUserGrpc;
import user.UserIdRequestGrpc;
import user.UserIdResponseGrpc;
import user.UserServiceGrpc;

@Service
public class UserClientService {
    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userserviceBlockingStub;
    public String checkUser(String email){
        UserIdRequestGrpc userIdRequestGrpc = UserIdRequestGrpc.newBuilder().setEmail(email).build();
        CheckUserGrpc checkUserGrpc = userserviceBlockingStub.getUserOrCreateNew(userIdRequestGrpc);
        return checkUserGrpc.getResult();
    }
}