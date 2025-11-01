package org.example.Grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import user.UserIdRequestGrpc;
import user.UserIdResponseGrpc;
import user.UserServiceGrpc;

@Service
public class UserClientService {
    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userserviceBlockingStub;
    public UserInfo getUserId(String email){
        UserIdRequestGrpc userIdRequestGrpc = UserIdRequestGrpc.newBuilder().setEmail(email).build();
        UserIdResponseGrpc userIdResponseGrpc = userserviceBlockingStub.getUser(userIdRequestGrpc);
        return UserInfo.builder().userId(Integer.valueOf(userIdResponseGrpc.getId())).address(userIdResponseGrpc.getAddress()).build();
    }
}
