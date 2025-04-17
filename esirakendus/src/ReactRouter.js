import {BrowserRouter, Navigate, Route, Routes} from "react-router-dom";
import {AuthContext, AuthProvider} from "./AuthContext";
import {useContext} from "react";
import Login from "./components/Login";
import Register from "./components/Register";
import {Home} from "./components/Home";
import BudgetForm from "./components/BudgetForm";
import BudgetListPage from "./components/BudgetListPage";
import * as PropTypes from "prop-types";
import Header from "./components/Header";

function ProtectedRoute({element, redirectTo}) {
    const {isAuthenticated} = useContext(AuthContext);
    return isAuthenticated ? element : <Navigate to={redirectTo}/>;
}

function GuestRoute({element, redirectTo}) {
    const {isAuthenticated} = useContext(AuthContext);
    return !isAuthenticated ? element : <Navigate to={redirectTo}/>;
}

BudgetListPage.propTypes = {type: PropTypes.string};

export const ReactRouter = () => {
    return (
        <BrowserRouter>
            <AuthProvider>
                <HeaderWrapper/>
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
                </Routes>
            </AuthProvider>
        </BrowserRouter>
    );
};

function HeaderWrapper() {
    const {isAuthenticated} = useContext(AuthContext);
    return <Header isLoggedIn={isAuthenticated}/>;
}