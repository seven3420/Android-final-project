"""
接口 1-2：账号模块
POST /api/login          登录，返回 token
GET  /api/getUserInfo    获取当前用户信息

实现要点：
    - 课程作业不引入 JWT：登录成功生成随机 token 存内存表，
      重启服务后 token 失效，客户端需重新登录
    - 需要登录的接口统一调 require_user()，从 Authorization 头解析 user_id，
      orders.py 里 9-13 号接口都依赖它
"""
import secrets
from fastapi import APIRouter, Header, HTTPException
from pydantic import BaseModel
from database import cursor
from utils import ok, fail, hash_password, verify_password

router = APIRouter()

# 简易内存 token 表（课程作业够用）
TOKEN_STORE: dict[str, int] = {}  # token -> user_id


class LoginBody(BaseModel):
    phone: str
    password: str


class RegisterBody(BaseModel):
    phone: str
    password: str


class ResetPasswordBody(BaseModel):
    phone: str
    password: str


def _check_phone(phone: str) -> bool:
    """手机号必须 11 位纯数字"""
    return len(phone) == 11 and phone.isdigit()


def require_user(token: str | None) -> int:
    """从 Authorization 头解析 user_id，没登录抛 1001"""
    if not token:
        raise HTTPException(1001, "未登录或 token 失效")
    token = token.replace("Bearer ", "")
    uid = TOKEN_STORE.get(token)
    if not uid:
        raise HTTPException(1001, "未登录或 token 失效")
    return uid


# ---------- 1. 登录 ----------
@router.post("/api/login")
def login(body: LoginBody):
    with cursor() as cur:
        cur.execute(
            "SELECT id, nickname, avatar, password FROM user WHERE phone=?",
            (body.phone,),
        )
        row = cur.fetchone()
        if not row or not verify_password(body.password, row["password"]):
            return fail(1001, "账号或密码错误")
        # 兼容历史明文数据：登录成功后自动升级为哈希存储
        if not row["password"].startswith("pbkdf2_sha256$"):
            cur.execute(
                "UPDATE user SET password=? WHERE id=?",
                (hash_password(body.password), row["id"]),
            )

    token = secrets.token_hex(16)
    TOKEN_STORE[token] = row["id"]
    return ok({
        "token": token,
        "userInfo": {
            "id": row["id"],
            "nickname": row["nickname"],
            "avatar": row["avatar"],
        },
    })


# ---------- 1.1 注册 ----------
@router.post("/api/register")
def register(body: RegisterBody):
    phone = body.phone.strip()
    if not _check_phone(phone):
        return fail(1002, "手机号格式不正确")
    if len(body.password) < 6:
        return fail(1004, "密码至少 6 位")

    with cursor() as cur:
        cur.execute("SELECT id FROM user WHERE phone=?", (phone,))
        if cur.fetchone():
            return fail(1003, "该手机号已注册")
        cur.execute(
            "INSERT INTO user (phone, password, nickname, avatar, create_time) "
            "VALUES (?, ?, ?, NULL, datetime('now', 'localtime'))",
            (phone, hash_password(body.password), f"影迷{phone[-4:]}"),
        )
    return ok()


# ---------- 1.2 重置密码 ----------
@router.post("/api/resetPassword")
def reset_password(body: ResetPasswordBody):
    phone = body.phone.strip()
    if not _check_phone(phone):
        return fail(1002, "手机号格式不正确")
    if len(body.password) < 6:
        return fail(1004, "密码至少 6 位")

    with cursor() as cur:
        cur.execute("SELECT id FROM user WHERE phone=?", (phone,))
        row = cur.fetchone()
        if not row:
            return fail(1005, "账号不存在")
        cur.execute(
            "UPDATE user SET password=? WHERE id=?",
            (hash_password(body.password), row["id"]),
        )
    return ok()


# ---------- 2. 获取用户信息 ----------
@router.get("/api/getUserInfo")
def get_user_info(authorization: str = Header(default=None)):
    uid = require_user(authorization)
    with cursor() as cur:
        cur.execute(
            "SELECT id, nickname, avatar FROM user WHERE id=?", (uid,),
        )
        row = cur.fetchone()
    if not row:
        raise HTTPException(2005, "用户不存在")
    return ok({"id": row["id"], "nickname": row["nickname"], "avatar": row["avatar"]})
