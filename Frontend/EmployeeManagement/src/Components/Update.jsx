
import React, { useState, useEffect } from 'react';

const Update = ({ employee, onUpdate, onEdit, showForm = false, onCancel }) => {

    const [user, setUser] = useState({
        name: '',
        email: '',
        department: '',
        designation: '',
        salary: ''
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    // Initialize form with selected employee details
    useEffect(() => {
        if (employee) {
            setUser({
                name: employee.name || '',
                email: employee.email || '',
                department: employee.department || '',
                designation: employee.designation || '',
                salary: employee.salary ?? ''
            });
        }
    }, [employee]);

    // Handle input changes
    const handleChange = (e) => {
        const { name, value } = e.target;

        setUser(prevUser => ({
            ...prevUser,
            [name]: value
        }));
    };

    // Submit updated employee details
    const handleSubmit = async (e) => {
        e.preventDefault();

        setLoading(true);
        setError('');
        setSuccess('');

        try {

            const token = localStorage.getItem("token");

            if (!token) {
                throw new Error("Please login again.");
            }

            const response = await fetch(
                `http://localhost:8080/employee/${employee.id}`,
                {
                    method: "PUT",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${token}`
                    },
                    body: JSON.stringify({
                        ...user,
                        salary: Number(user.salary)
                    })
                }
            );

            const data = await response.text();

            if (!response.ok) {
                throw new Error(data || "Unable to update employee");
            }

            setSuccess("Employee updated successfully!");

            onUpdate();

        } catch (err) {

            console.error("Update failed:", err);
            setError(err.message);

        } finally {
            setLoading(false);
        }
    };

    // Display Update button in employee table
    if (!showForm) {
        return (
            <button
                type="button"
                onClick={onEdit}
                className="border bg-blue-300 rounded-lg p-1"
            >
                Update
            </button>
        );
    }

    return (
        <div className="border rounded-lg p-4 m-4 bg-white">

            <h2 className="text-xl font-bold mb-3">
                Update Employee
            </h2>

            {error && (
                <p className="text-red-600 mb-2">
                    {error}
                </p>
            )}

            {success && (
                <p className="text-green-600 mb-2">
                    {success}
                </p>
            )}

            <form onSubmit={handleSubmit} className="flex flex-col gap-3">

                <input
                    name="name"
                    value={user.name}
                    onChange={handleChange}
                    placeholder="Name"
                    required
                    className="border p-2"
                />

                <input
                    name="email"
                    type="email"
                    value={user.email}
                    onChange={handleChange}
                    placeholder="Email"
                    required
                    className="border p-2"
                />

                <input
                    name="department"
                    value={user.department}
                      pattern="[A-Za-z ]+"
    title="Department should contain only letters and spaces"
    
                    onChange={handleChange}
                    placeholder="Department"
                    required
                    className="border p-2"
                />

                <input
                    name="designation"
                    value={user.designation}
                      pattern="[A-Za-z ]+"
    title="Designation should contain only letters and spaces"
    
                    onChange={handleChange}
                    placeholder="Designation"
                    required
                    className="border p-2"
                />

                <input
                    name="salary"
                    type="number"
                    min="0.01"
                    step="0.01"
                    value={user.salary}
                    onChange={handleChange}
                    placeholder="Salary"
                    required
                    className="border p-2"
                />

                <div className="flex gap-3">

                    <button
                        type="submit"
                        disabled={loading}
                        className="bg-green-400 p-2 rounded disabled:opacity-50"
                    >
                        {loading ? "Updating..." : "Save Changes"}
                    </button>

                    <button
                        type="button"
                        onClick={onCancel}
                        disabled={loading}
                        className="bg-gray-300 p-2 rounded"
                    >
                        Cancel
                    </button>

                </div>

            </form>
        </div>
    );
};

export default Update;
