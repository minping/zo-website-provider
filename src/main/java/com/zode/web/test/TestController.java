package com.zode.web.test;

import com.zo.platform.sdk.common.Result;
import com.zo.platform.starter.mq.DelayLevel;
import com.zo.platform.starter.mq.MqSender;
import com.zo.platform.starter.session.AuthIgnore;
import org.apache.rocketmq.client.producer.SendResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhoump
 * @date 2026/11/25
 * @purpose
 */
@AuthIgnore
@RestController()
@RequestMapping("/test")
public class TestController {



    @GetMapping("/mq")
    public Result mq(){
        return Result.me().success();
    }
}
