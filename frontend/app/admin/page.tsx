"use client";

import { useEffect, useState, FormEvent } from "react";
import { useAuth } from "../context/AuthContext";
import apiClient from "@/lib/apiClient";
import { AxiosError } from "axios";

// Định nghĩa kiểu dữ liệu User (backend trả về)
interface User {
  id: number;
  username: string;
  email: string;
  roles: { name: string }[];
  enabled: boolean; // Giả sử backend có trường này
  // Thêm các trường khác nếu cần (ví dụ: createdAt)
}

// Định nghĩa kiểu dữ liệu cho Role (từ backend)
interface Role {
  id: number;
  name: string; // "ROLE_ADMIN", "ROLE_SC_STAFF", ...
}

export default function UserManagementPage() {
  const { user } = useAuth(); // (Đã check auth ở layout rồi, ở đây dùng để lấy tên)

  // === State cho Bảng User ===
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  
  // (Chúng ta sẽ cần danh sách Role cho form)
  const [roles, setRoles] = useState<Role[]>([]);

  // === State cho Form Tạo Mới ===
  const [newUsername, setNewUsername] = useState("");
  const [newEmail, setNewEmail] = useState("");
  const [newRole, setNewRole] = useState("ROLE_SC_TECHNICIAN"); // Mặc định
  const [newPassword, setNewPassword] = useState("");
  const [formMessage, setFormMessage] = useState<string | null>(null);

  // === (1) State cho Modal Chỉnh sửa === 
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingUser, setEditingUser] = useState<User | null>(null);
  const [editEmail, setEditEmail] = useState("");
  const [editRoles, setEditRoles] = useState<string[]>([]); // Sẽ lưu các tên Role
  const [editMessage, setEditMessage] = useState<string | null>(null);

  // === (1) Logic Tải Dữ liệu ===
  const fetchUsers = async () => {
    try {
      const response = await apiClient.get('/users');
      setUsers(response.data);
      setError(null);
    } catch (err) {
      setError("Không thể tải danh sách người dùng.");
    } finally {
      setLoading(false);
    }
  };
  
  // (Chúng ta cũng cần tải danh sách Role để điền vào <select>)
  // (Lưu ý: Bạn CẦN tạo API này ở backend: GET /api/roles, bảo vệ bằng 'MANAGE_USERS')
  const fetchRoles = async () => {
    try {
      // (1) Gọi API public /api/roles/public (không cần auth)
      const response = await apiClient.get('/roles/public');
      setRoles(response.data);
      
    } catch (error) {
      console.error("Không thể tải danh sách vai trò", error);
      // (2) Báo lỗi nếu không tải được (rất quan trọng)
      setError("Lỗi: Không thể tải danh sách vai trò. Form tạo user sẽ không hoạt động.");
    }
  };

  useEffect(() => {
    fetchUsers();
    fetchRoles();
  }, []); // Chạy 1 lần khi component tải

  // === (2) Logic Tạo User (Form Submit) ===
  const handleCreateUser = async (e: FormEvent) => {
    e.preventDefault();
    setFormMessage("Đang tạo...");

    try {

      const response = await apiClient.post('/users', {
        username: newUsername,
        email: newEmail,
        password: newPassword,
        roles: [newRole] // Gửi tên Role dưới dạng mảng string
      });

      setFormMessage("Tạo user thành công!");
      
      // Reset form
      setNewUsername("");
      setNewEmail("");
      setNewPassword("");
      setNewRole("ROLE_SC_TECHNICIAN");
      
      // Tải lại bảng user để hiển thị người mới
      fetchUsers(); 
      
    } catch (err) {
      if (err instanceof AxiosError) {
        setFormMessage(`Lỗi: ${err.response?.data?.message || err.message}`);
      } else {
        setFormMessage("Đã xảy ra lỗi không xác định.");
      }
    }
  };
  
  // === (3) Xử lý hiển thị (Render) ===
  
  if (loading) {
    return <div>Đang tải dữ liệu...</div>
  }
  
  if (error) {
     return <div className="text-danger">{error}</div>
  }
  
  // === (4) Logic Bật/Tắt User ===
  const handleToggleStatus = async (userId: number, currentStatus: boolean) => {
    // Hỏi xác nhận
    const action = currentStatus ? "vô hiệu hóa" : "kích hoạt";
    if (!confirm(`Bạn có chắc muốn ${action} người dùng này không?`)) {
      return;
    }

    try {
      // (1) Gọi API MỚI
      await apiClient.put(`/users/${userId}/toggle-status`);
      
      // (2) Tải lại (refresh) bảng user để cập nhật
      fetchUsers(); 
      
    } catch (err) {
      if (err instanceof AxiosError) {
        setError(`Lỗi: ${err.response?.data?.message || err.message}`);
      } else {
        setError("Đã xảy ra lỗi không xác định khi cập nhật.");
      }
    }
  };

  // === (5) Logic cho Modal "Edit" ===

  // Khi nhấn nút Bút chì (Edit)
  const handleEditClick = (userToEdit: User) => {
    setEditingUser(userToEdit);
    setEditEmail(userToEdit.email);
    // Lấy danh sách TÊN vai trò của user (ví dụ: ["ROLE_ADMIN"])
    setEditRoles(userToEdit.roles.map(role => role.name)); 
    setIsModalOpen(true);
    setEditMessage(null);
  };

  // Khi đóng modal
  const handleModalClose = () => {
    setIsModalOpen(false);
    setEditingUser(null);
  };

  // Khi nhấn Submit (Lưu) trên modal
  const handleUpdateSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!editingUser) return;

    setEditMessage("Đang cập nhật...");

    try {
      await apiClient.put(`/users/${editingUser.id}`, {
        email: editEmail,
        roles: editRoles, // Gửi mảng tên role
      });

      setEditMessage("Cập nhật thành công!");
      handleModalClose(); // Đóng modal
      fetchUsers(); // Tải lại bảng

    } catch (err) {
      if (err instanceof AxiosError) {
        setEditMessage(`Lỗi: ${err.response?.data?.message || err.message}`);
      } else {
        setEditMessage("Đã xảy ra lỗi không xác định.");
      }
    }
  };

  // Hàm để xử lý khi check/uncheck các vai trò trong modal
  const handleRoleCheckboxChange = (roleName: string) => {
    setEditRoles(prevRoles => 
      prevRoles.includes(roleName)
        ? prevRoles.filter(r => r !== roleName) // Bỏ chọn (uncheck)
        : [...prevRoles, roleName] // Thêm (check)
    );
  };

  // (Đây là JSX từ file HTML của bạn, đã được kết nối data)
  return (
    <>
      {/* PageHeading */}
      <div className="flex flex-wrap justify-between items-center gap-3 mb-8">
        <p className="text-4xl font-black leading-tight tracking-tighter text-gray-900 dark:text-white min-w-72">User Account Management</p>
      </div>

      {/* === (6) EDIT USER MODAL === */}
      {isModalOpen && editingUser && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
          <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 p-6 w-full max-w-md">

            <div className="flex justify-between items-center mb-6">
              <h2 className="text-xl font-bold text-gray-900 dark:text-white">
                Edit User: {editingUser.username}
              </h2>
              <button onClick={handleModalClose} className="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800">
                <span className="material-symbols-outlined text-base">close</span>
              </button>
            </div>

            <form className="flex flex-col gap-4" onSubmit={handleUpdateSubmit}>
              <label className="flex flex-col">
                <p className="text-sm font-medium pb-2 text-gray-700 dark:text-gray-300">Email Address</p>
                <input 
                  className="form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 focus:ring-primary/50 border border-gray-300 dark:border-gray-700 bg-background-light dark:bg-background-dark focus:border-primary h-12 placeholder:text-secondary-text px-3 text-sm font-normal leading-normal"
                  type="email" 
                  value={editEmail}
                  onChange={(e) => setEditEmail(e.target.value)}
                  required
                />
              </label>

              <div className="flex flex-col">
                <p className="text-sm font-medium pb-2 text-gray-700 dark:text-gray-300">Roles</p>
                <div className="grid grid-cols-2 gap-2">
                  {/* Lặp qua TẤT CẢ các vai trò có thể có */}
                  {roles.map(role => (
                    <label key={role.id} className="flex items-center gap-2 p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800">
                      <input 
                        type="checkbox"
                        className="form-checkbox rounded text-primary focus:ring-primary"
                        checked={editRoles.includes(role.name)} // Kiểm tra xem user có role này không
                        onChange={() => handleRoleCheckboxChange(role.name)}
                      />
                      <span className="text-sm text-gray-700 dark:text-gray-300">
                        {role.name.replace('ROLE_', '')}
                      </span>
                    </label>
                  ))}
                </div>
              </div>

              {editMessage && <p className="text-sm text-secondary-text">{editMessage}</p>}

              <button 
                className="w-full bg-primary text-white font-medium py-3 px-4 rounded-lg hover:bg-primary/90 mt-4" 
                type="submit"
              >
                Save Changes
              </button>
            </form>
          </div>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left Column: Registration Form */}
        <div className="lg:col-span-1">
          <div className="bg-white dark:bg-gray-900/50 rounded-xl border border-gray-200 dark:border-gray-800 p-6">
            <h2 className="text-xl font-bold leading-tight tracking-tight text-gray-900 dark:text-white mb-6">Create New User Account</h2>
            
            <form className="flex flex-col gap-4" onSubmit={handleCreateUser}>
              
              <label className="flex flex-col">
                <p className="text-sm font-medium leading-normal pb-2 text-gray-700 dark:text-gray-300">Username (Tên đăng nhập)</p>
                <input 
                  className="form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 focus:ring-primary/50 border border-gray-300 dark:border-gray-700 bg-background-light dark:bg-background-dark focus:border-primary h-12 placeholder:text-secondary-text px-3 text-sm font-normal leading-normal"
                  placeholder="Enter username" 
                  value={newUsername}
                  onChange={(e) => setNewUsername(e.target.value)}
                  required
                />
              </label>
              <label className="flex flex-col">
                <p className="text-sm font-medium leading-normal pb-2 text-gray-700 dark:text-gray-300">Email Address</p>
                <input 
                  className="form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 focus:ring-primary/50 border border-gray-300 dark:border-gray-700 bg-background-light dark:bg-background-dark focus:border-primary h-12 placeholder:text-secondary-text px-3 text-sm font-normal leading-normal"
                  placeholder="Enter user's email address" 
                  type="email" 
                  value={newEmail}
                  onChange={(e) => setNewEmail(e.target.value)}
                  required
                />
              </label>
              <label className="flex flex-col">
                <p className="text-sm font-medium leading-normal pb-2 text-gray-700 dark:text-gray-300">Role</p>
                <select 
                  className="form-select flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 focus:ring-primary/50 border border-gray-300 dark:border-gray-700 bg-background-light dark:bg-background-dark focus:border-primary h-12 px-3 text-sm font-normal leading-normal"
                  value={newRole}
                  onChange={(e) => setNewRole(e.target.value)}
                  required
                >
                  {roles.map(r => (
                    <option key={r.id} value={r.name}>{r.name.replace('ROLE_', '')}</option>
                  ))}
                </select>
              </label>
              <label className="flex flex-col">
                <p className="text-sm font-medium leading-normal pb-2 text-gray-700 dark:text-gray-300">Create Password</p>
                <input 
                  className="form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 focus:ring-primary/50 border border-gray-300 dark:border-gray-700 bg-background-light dark:bg-background-dark focus:border-primary h-12 placeholder:text-secondary-text px-3 text-sm font-normal leading-normal"
                  placeholder="Enter a secure password" 
                  type="password" 
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                  required
                  minLength={6}
                />
              </label>
              
              {formMessage && <p className="text-sm text-secondary-text">{formMessage}</p>}
              
              <button 
                className="w-full bg-primary text-white font-medium py-3 px-4 rounded-lg hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary dark:focus:ring-offset-background-dark mt-4" 
                type="submit"
              >
                Create Account
              </button>
            </form>
          </div>
        </div>

        {/* Right Column: User Management Table */}
        <div className="lg:col-span-2">
          <div className="bg-white dark:bg-gray-900/50 rounded-xl border border-gray-200 dark:border-gray-800">
            <div className="p-6">
              <h2 className="text-xl font-bold leading-tight tracking-tight text-gray-900 dark:text-white">Existing Users ({users.length})</h2>
              {/* (Search/Filter controls - giữ nguyên) */}
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="text-xs text-secondary-text dark:text-gray-400 uppercase bg-gray-50 dark:bg-gray-900">
                  <tr>
                    <th className="px-6 py-3" scope="col">User Details</th>
                    <th className="px-6 py-3" scope="col">Role</th>
                    <th className="px-6 py-3" scope="col">Status</th>
                    {/* <th className="px-6 py-3" scope="col">Date Joined</th> */}
                    <th className="px-6 py-3 text-right" scope="col">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((user) => (
                    <tr key={user.id} className="border-b border-gray-200 dark:border-gray-800">
                      <td className="px-6 py-4 font-medium text-gray-900 dark:text-white">
                        <div className="font-medium">{user.username}</div>
                        <div className="text-xs text-secondary-text">{user.email}</div>
                      </td>
                      <td className="px-6 py-4">
                        {user.roles.map(r => r.name.replace('ROLE_', '')).join(', ')}
                      </td>
                      <td className="px-6 py-4">
                        {user.enabled ? (
                           <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-success/10 text-success">Active</span>
                        ) : (
                           <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-500/10 text-secondary-text">Inactive</span>
                        )}
                      </td>
                      {/* <td className="px-6 py-4">{user.createdAt}</td> */}
                      <td className="px-6 py-4 text-right">
                        <div className="flex justify-end gap-2">
                          <button className="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800" title="Edit User"
                          onClick={() => handleEditClick(user)}>
                            <span className="material-symbols-outlined text-base">edit</span>
                          </button>
                          <button className="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800" title={user.enabled ? "Deactivate Account" : "Activate Account"}
                          onClick={() => handleToggleStatus(user.id, user.enabled)}>
                            {user.enabled ? (
                              <span className="material-symbols-outlined text-base text-danger">toggle_off</span>
                            ) : (
                              <span className="material-symbols-outlined text-base text-success">toggle_on</span>
                            )}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}