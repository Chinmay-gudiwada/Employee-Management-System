
import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import AdminDashboard from './AdminDashboard';
import UserDashboard from './UserDashboard';
import { refreshAccessToken } from '../authService';

const Dashboard = () => {
    const navigate = useNavigate();

    const [employee, setEmployee] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchProfile = async () => {
            let token = localStorage.getItem("token");

            if (!token) {
                navigate("/login");
                return;
            }

            try {
                // First attempt: use existing access token
                let response = await fetch(
                    "http://localhost:8080/employee/profile",
                    {
                        method: "GET",
                        headers: {
                            "Authorization": `Bearer ${token}`
                        }
                    }
                );

                // If access token expired, refresh it
                if (response.status === 401) {
                    const refreshData = await refreshAccessToken();

                    token = refreshData.token;

                    if (!token) {
                        throw new Error("New access token not received");
                    }

                    localStorage.setItem("token", token);

                    // Retry profile API with new access token
                    response = await fetch(
                        "http://localhost:8080/employee/profile",
                        {
                            method: "GET",
                            headers: {
                                "Authorization": `Bearer ${token}`
                            }
                        }
                    );
                }

                if (!response.ok) {
                    throw new Error("Unable to fetch employee profile");
                }

                const data = await response.json();
                setEmployee(data);
            }
            catch (error) {
                console.log("Profile error:", error);

                localStorage.removeItem("token");
                localStorage.removeItem("user");

                navigate("/login");
            }
            finally {
                setLoading(false);
            }
        };

        fetchProfile();

    }, [navigate]);

    if (loading) {
        return <h2>Loading...</h2>;
    }

    if (!employee) {
        return null;
    }

    if (employee.role === "ADMIN") {
        return <AdminDashboard employee={employee}/>;
    }

    if (employee.role === "USER") {
        return <UserDashboard employee={employee}/>;
    }

    return <h2>Invalid employee role.</h2>;
};

export default Dashboard;
