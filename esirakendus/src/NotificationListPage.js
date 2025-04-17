import React from 'react';
import {useNotifications} from './NotificationProvider';
import {ToastContainer} from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';

const NotificationsListPage = () => {
    const {notifications} = useNotifications();

    return (
        <div className="p-4">
            <ToastContainer/>
            <h2 className="text-xl font-bold mb-4">Notifications</h2>
            <ul className="space-y-2">
                {notifications.map((n, i) => (
                    <li key={i} className="bg-white shadow p-3 rounded">
                        <div className="text-sm text-gray-600">{n.message}</div>
                        <div className="text-xs text-gray-400">From: {n.actionUser?.actionUserEmail}</div>
                    </li>
                ))}
            </ul>
        </div>
    );
};

export default NotificationsListPage;
