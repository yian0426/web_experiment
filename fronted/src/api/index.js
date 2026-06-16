import request from "@/utils/request";

// ============ 认证相关 API ============

/** 用户注册 */
export function register(data) {
  return request.post("/auth/register", data);
}

/** 用户登录 */
export function login(data) {
  return request.post("/auth/login", data);
}

/** 修改密码 */
export function changePassword(data) {
  return request.post("/auth/changePassword", data);
}

/** 更新头像 */
export function updateAvatar(data) {
  return request.post("/auth/updateAvatar", data);
}

/** 根据 id 获取用户信息 */
export function getUserInfo(id) {
  return request.get("/auth/userInfo", { params: { id } });
}

// ============ 一般用户 CRUD ============

/** 查询所有用户 */
export function getUsers() {
  return request.get("/users");
}

/** 搜索用户 */
export function searchUsers(name) {
  return request.get("/users/search", { params: { name } });
}

/** 根据 id 查询 */
export function getUserById(id) {
  return request.get(`/users/${id}`);
}

/** 新增用户 */
export function createUser(data) {
  return request.post("/users", data);
}

/** 更新用户 */
export function updateUser(id, data) {
  return request.put(`/users/${id}`, data);
}

/** 删除用户 */
export function deleteUser(id) {
  return request.delete(`/users/${id}`);
}

// ============ 文章管理 ============

export function getArticles() {
  return request.get("/articles");
}
export function searchArticles(title) {
  return request.get("/articles/search", { params: { title } });
}
export function createArticle(data) {
  return request.post("/articles", data);
}
export function updateArticle(id, data) {
  return request.put(`/articles/${id}`, data);
}
export function deleteArticle(id) {
  return request.delete(`/articles/${id}`);
}
