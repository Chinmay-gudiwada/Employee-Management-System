
import React from 'react';
import CRUD from './CRUD';
import DashboardLayout from './DashboardLayout';

const UserDashboard = ({ employee }) => {

    return (
        <DashboardLayout
            employee={employee}
            title="User Dashboard"
            description="View and manage your employee account information."
        >

            <div className="mb-6">
                <h3 className="text-xl font-bold text-slate-800">
                    Employee Details
                </h3>

                <p className="text-sm text-slate-500 mt-1">
                    View your employee information.
                </p>
            </div>

            <CRUD user={employee} />

        </DashboardLayout>
    );
};

export default UserDashboard;
