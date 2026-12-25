
import React from 'react';
import CRUD from './CRUD';
import DashboardLayout from './DashboardLayout';

const AdminDashboard = ({ employee }) => {

    return (
        <DashboardLayout
            employee={employee}
            title="Admin Dashboard"
            description="Manage employee records and account information."
        >

            <div className="mb-6">
                <h3 className="text-xl font-bold text-slate-800">
                    Employee Management
                </h3>

                <p className="text-sm text-slate-500 mt-1">
                    Create, view, update and delete employee records.
                </p>
            </div>

            <CRUD user={employee} />

        </DashboardLayout>
    );
};

export default AdminDashboard;
