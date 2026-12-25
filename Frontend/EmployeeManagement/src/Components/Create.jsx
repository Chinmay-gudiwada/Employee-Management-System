import React, { useState } from 'react';

const Create = ({ role }) => {
    const initialForm = {
        name: '',
        initialPassword: '',
        email: '',
        department: '',
        designation: '',
        salary: ''
    };

    const [user, setUser] = useState(initialForm);
    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState('');
    const [error, setError] = useState('');

    const handleChange = (e) => {
        const { name, value } = e.target;

        setUser(prev => ({
            ...prev,
            [name]: value
        }));

        setError('');
        setSuccess('');
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        setLoading(true);
        setError('');
        setSuccess('');

        try {
            const token = localStorage.getItem('token');

            if (!token) {
                throw new Error('Please login again.');
            }

            const response = await fetch('http://localhost:8080/employee', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({
                    ...user,
                    salary: Number(user.salary)
                })
            });

            const data = await response.text();

            if (!response.ok) {
                throw new Error(data || 'Employee creation failed.');
            }

            setSuccess(data || 'Employee created successfully!');
            setUser(initialForm);

        } catch (err) {
            setError(err.message || 'Something went wrong.');
        } finally {
            setLoading(false);
        }
    };

    if (role !== 'ADMIN') {
        return <p className="text-red-600">You are not authorized to create employees.</p>;
    }

    return (
        <div className="flex justify-center p-4">
            <div className="w-full max-w-lg rounded-xl shadow-md bg-white p-6">

                <h2 className="text-3xl text-center font-semibold mb-6">
                    Create Employee
                </h2>

                {success && (
                    <p className="bg-green-100 text-green-700 p-3 rounded-lg mb-4">
                        {success}
                    </p>
                )}

                {error && (
                    <p className="bg-red-100 text-red-700 p-3 rounded-lg mb-4">
                        {error}
                    </p>
                )}

                <form className="flex flex-col gap-2" onSubmit={handleSubmit}>

                    <label>Name:</label>
                    <input
                        className="border rounded-xl px-3 py-2"
                        type="text"
                        name="name"
                        value={user.name}
                        onChange={handleChange}
                        required
                    />

                    <label>Password:</label>
                    <input
                        className="border rounded-xl px-3 py-2"
                        type="password"
                        name="initialPassword"
                        value={user.initialPassword}
                        onChange={handleChange}
                        minLength={8}
                        required
                    />

                    <label>Email:</label>
                    <input
                        className="border rounded-xl px-3 py-2"
                        type="email"
                        name="email"
                        value={user.email}
                        onChange={handleChange}
                        required
                    />

                    <label>Department:</label>
                    <input
                        className="border rounded-xl px-3 py-2"
                        type="text"
                        name="department"
                        value={user.department}
                        onChange={handleChange}
                        pattern="[A-Za-z ]+"
                        title="Only letters and spaces are allowed"
                        required
                    />

                    <label>Designation:</label>
                    <input
                        className="border rounded-xl px-3 py-2"
                        type="text"
                        name="designation"
                        value={user.designation}
                        onChange={handleChange}
                        pattern="[A-Za-z ]+"
                        title="Only letters and spaces are allowed"
                        required
                    />

                    <label>Salary:</label>
                    <input
                        className="border rounded-xl px-3 py-2"
                        type="number"
                        name="salary"
                        value={user.salary}
                        onChange={handleChange}
                        min="0.01"
                        step="0.01"
                        required
                    />

                    <button
                        className="bg-green-500 hover:bg-green-600 text-white rounded-xl w-full py-2 mt-3 disabled:opacity-50"
                        type="submit"
                        disabled={loading}
                    >
                        {loading ? 'Creating...' : 'Create Employee'}
                    </button>

                </form>
            </div>
        </div>
    );
};

export default Create;
