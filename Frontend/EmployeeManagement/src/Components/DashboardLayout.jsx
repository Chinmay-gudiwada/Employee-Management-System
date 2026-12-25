
import React from 'react';
import { useNavigate } from 'react-router-dom';
import { logoutEmployee } from '../authService';

const DashboardLayout = ({ employee, title, description, children }) => {
    const navigate = useNavigate();

    const handleLogout = async () => {
        try {
            await logoutEmployee();
        } catch (error) {
            console.error("Logout failed:", error);
        } finally {
            localStorage.removeItem("token");
            localStorage.removeItem("user");
            navigate("/login");
        }
    };

    return (
        <div className="min-h-screen bg-slate-100">

            {/* Header */}
            <header className="bg-white shadow-sm border-b border-slate-200">
                <div className="max-w-7xl mx-auto px-6 py-4 flex flex-col sm:flex-row justify-between items-center gap-4">

                    <div>
                        <h1 className="text-2xl font-bold text-slate-800">
                            Employee Management
                        </h1>
                        <p className="text-sm text-slate-500 mt-1">
                            {title}
                        </p>
                    </div>

                    <div className="flex items-center gap-4">

                        <div className="flex items-center gap-3">
                            <div className="w-10 h-10 rounded-full bg-blue-100 text-blue-700 flex items-center justify-center font-bold text-lg">
                                {employee?.name?.charAt(0)?.toUpperCase()}
                            </div>

                            <div>
                                <p className="font-semibold text-slate-800">
                                    {employee?.name}
                                </p>
                                <p className="text-xs text-slate-500">
                                    {employee?.role}
                                </p>
                            </div>
                        </div>

                        <button
                            onClick={handleLogout}
                            className="bg-red-500 hover:bg-red-600 text-white px-5 py-2 rounded-lg font-medium transition duration-200 shadow-sm"
                        >
                            Logout
                        </button>

                    </div>
                </div>
            </header>

            {/* Main Content */}
            <main className="max-w-7xl mx-auto px-6 py-10">

                {/* Welcome */}
                <div className="mb-8">
                    <h2 className="text-3xl font-bold text-slate-800">
                        Welcome back, {employee?.name}!
                    </h2>

                    <p className="text-slate-500 mt-2">
                        {description}
                    </p>
                </div>

                {/* Dashboard Content */}
                <section className="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 md:p-8">

                    {children}

                </section>

                {/* Footer */}
                <footer className="text-center text-sm text-slate-400 mt-8">
                    Employee Management System
                </footer>

            </main>
        </div>
    );
};

export default DashboardLayout;
