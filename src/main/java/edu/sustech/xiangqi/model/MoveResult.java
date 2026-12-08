package edu.sustech.xiangqi.model;

//走子结果：成功 / 不符合走法规则 / 走后己方将帅被将军
public enum MoveResult {
    SUCCESS, ILLEGAL, SELF_CHECK
}
