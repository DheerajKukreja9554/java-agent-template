package com.embabel.template.agent;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;

import com.embabel.agent.api.annotation.AchievesGoal;
import com.embabel.agent.api.annotation.Action;
import com.embabel.agent.api.annotation.Agent;
import com.embabel.agent.api.common.OperationContext;
import com.embabel.agent.api.common.autonomy.AgentInvocation;

record TestRequest(String name) {
}

record FirstTestResponse(String greeting) {
}

record SecondTestResponse(String farewell) {
}

record ThirdTestResponse(String status) {
}

record FinalResult(FirstTestResponse first, SecondTestResponse second, ThirdTestResponse third) {
}

@ShellComponent
@Agent(description = "Test agent with multiple goals")
record TestMultipleGoals(OperationContext operationContext) {
    @ShellMethod("Generate a final test response")
    void testResponse() {
        AgentInvocation.create(operationContext.agentPlatform(), FinalResult.class)
            .invokeAsync(new TestRequest("Alice"))
            .thenAccept(result -> System.out.println("Final result: " + result.toString()));
    }

    @AchievesGoal(description = "Complete all first action and return the first result")
    @Action(description = "First action that greets the user and will be used by subsequent actions")
    public FirstTestResponse firstAction(TestRequest request) {
        return new FirstTestResponse("Hello, " + request.name());
    }

    @AchievesGoal(description = "Complete all second action and return the second result")
    @Action(description = "Second action that bids farewell to the user and will be used by subsequent actions")
    public SecondTestResponse secondAction(TestRequest request, FirstTestResponse first) {
        return new SecondTestResponse("Goodbye, " + request.name());
    }

    @AchievesGoal(description = "Complete all third action and return the third result")
    @Action(description = "Third action that provides a status update and will be used by subsequent actions")
    public ThirdTestResponse thirdAction(TestRequest request, FirstTestResponse first, SecondTestResponse second) {
        return new ThirdTestResponse("Status: OK for " + request.name());
    }

    @AchievesGoal(description = "Complete all the actions and returns the final result")
    @Action(description = "Final action that combines results from all previous actions")
    public FinalResult finalAction(TestRequest testRequest, FirstTestResponse first, SecondTestResponse second,
            ThirdTestResponse third) {
        return new FinalResult(first, second, third);
    }
}
