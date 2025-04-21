import {BrowserRouter, Navigate, Route, Routes} from "react-router-dom";
import {AuthContext, AuthProvider} from "./authentication/AuthContext";
import {useContext} from "react";
import Login from "./authentication/Login";
import Register from "./authentication/Register";
import {Home} from "./components/Home";
import BudgetForm from "./components/BudgetForm";
import BudgetListPage from "./components/BudgetListPage";
import PropTypes from "prop-types";
import {NotificationProvider} from "./notifications/NotificationProvider";
import NotificationsListPage from "./notifications/NotificationListPage";
import {ToastContainer} from "react-toastify";
import Header from "./components/Header";

function ProtectedRoute({element, redirectTo}) {
    const {isAuthenticated, loading} = useContext(AuthContext);
    if (loading) return null;
    return isAuthenticated ? element : <Navigate to={redirectTo}/>;
}

function GuestRoute({element, redirectTo}) {
    const {isAuthenticated, loading} = useContext(AuthContext);
    if (loading) return null;
    return !isAuthenticated ? element : <Navigate to={redirectTo}/>;
}


BudgetListPage.propTypes = {type: PropTypes.string};

export const ReactRouter = () => {
    return (
        <BrowserRouter>
            <AuthProvider>
                <AppWithAuth/>
            </AuthProvider>
        </BrowserRouter>
    );
};

function AppWithAuth() {
    const {isAuthenticated, loading} = useContext(AuthContext);

    if (loading) return null;

    const appContent = (
        <>
            <HeaderWrapper/>
            <ToastContainer
                position="top-right"
                autoClose={false}
                closeOnClick
                draggable
                pauseOnHover
            />
            <Routes>
                <Route path="/" element={<ProtectedRoute element={<Home/>} redirectTo="/login"/>}/>
                <Route path="/login" element={<GuestRoute element={<Login/>} redirectTo="/"/>}/>
                <Route path="/register" element={<GuestRoute element={<Register/>} redirectTo="/"/>}/>
                <Route path="/budget/create"
                       element={<ProtectedRoute element={<BudgetForm/>} redirectTo="/login"/>}/>
                <Route path="/expense"
                       element={<ProtectedRoute element={<BudgetListPage type="expense"/>} redirectTo="/login"/>}/>
                <Route path="/saving"
                       element={<ProtectedRoute element={<BudgetListPage type="saving"/>} redirectTo="/login"/>}/>
                <Route path="/notifications"
                       element={<ProtectedRoute element={<NotificationsListPage/>} redirectTo="/login"/>}/>
                <Route
                    path="*"
                    element={
                        isAuthenticated ? <Navigate to="/" replace/> : <Navigate to="/login" replace/>
                    }
                />
            </Routes>
        </>
    );

    return isAuthenticated ? (
        <NotificationProvider>
            {appContent}
        </NotificationProvider>
    ) : appContent;
}

function HeaderWrapper() {
    const {isAuthenticated} = useContext(AuthContext);
    return <Header isLoggedIn={isAuthenticated}/>;
}
