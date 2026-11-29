"""
统一响应体：所有接口都返回 {code, msg, data}

    code = 0          成功
    code = 400        参数不合法
    code = 1001       未登录 / token 失效
    code = 2001~2005  业务错误：座位被占、库存不足、价格变动、订单失效、订单不存在
    code = 1002~1005  账号模块：手机号格式、已注册、密码长度、账号不存在

HTTP 状态码始终是 200，客户端只判断 body 里的 code，
避免 Android 端还要同时处理网络层异常和业务异常。
"""
import hashlib
import hmac
import secrets

# PBKDF2 迭代次数，越高越安全但越慢
PBKDF2_ROUNDS = 120000
HASH_PREFIX = "pbkdf2_sha256"


def hash_password(password: str) -> str:
    """生成带随机盐的密码哈希，格式：pbkdf2_sha256$盐$哈希"""
    salt = secrets.token_hex(16)
    digest = hashlib.pbkdf2_hmac("sha256", password.encode(), bytes.fromhex(salt), PBKDF2_ROUNDS)
    return f"{HASH_PREFIX}${salt}${digest.hex()}"


def verify_password(password: str, stored: str) -> bool:
    """校验密码；兼容早期明文数据（后续登录成功时会自动升级为哈希）"""
    if not stored:
        return False
    if not stored.startswith(HASH_PREFIX + "$"):
        return hmac.compare_digest(password, stored)
    try:
        _, salt, expected = stored.split("$", 2)
        digest = hashlib.pbkdf2_hmac(
            "sha256", password.encode(), bytes.fromhex(salt), PBKDF2_ROUNDS
        )
    except (ValueError, TypeError):
        return False
    return hmac.compare_digest(digest.hex(), expected)


def ok(data=None, msg="ok"):
    """成功响应：code 固定 0"""
    return {"code": 0, "msg": msg, "data": data}


def fail(code: int, msg: str):
    """失败响应：data 固定 None，错误码见模块说明"""
    return {"code": code, "msg": msg, "data": None}


def image_url(base: str, path: str | None) -> str | None:
    """把库里存的相对路径拼成完整 URL

    数据库只存 static/posters/xxx.jpg，接口按本次请求的地址拼接：
    电脑访问返回 http://localhost:9000/...，手机访问自动变成 http://192.168.x.x:9000/...，
    客户端（Glide）拿到就能直接加载，不需要自己拼 baseUrl。
    """
    if not path:
        return None
    if path.startswith(("http://", "https://")):
        return path  # 兼容以后换成外链或 CDN 的情况
    return base.rstrip("/") + "/" + path.lstrip("/")
