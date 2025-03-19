import React from "react";
import {BrowserRouter, Navigate, Route, Routes} from 'react-router-dom';
import {Login} from "./Login";
import BudgetForm from "./BudgetForm";
import PropTypes from "prop-types";
import BudgetListPage from "./BudgetListPage";
import App from "./App";
import {getToken, isTokenValid} from "./Auth";
import {Home} from "./Home";

const ProtectedRoute = ({element, redirectTo}) => {
    const isAuthenticated = async () => {
        const token = await getToken();
        return isTokenValid(token);

    };

    return isAuthenticated() ? element : <Navigate to={redirectTo}/>;
};

ProtectedRoute.propTypes = {
    element: PropTypes.element.isRequired,
    redirectTo: PropTypes.string.isRequired,
};

export const ReactRouter = () => {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<ProtectedRoute element={<Home/>} redirectTo="/login"/>}/>
                <Route path="/app" element={<ProtectedRoute element={<App/>} redirectTo="/login"/>}/>
                <Route path="/budget/create" element={<ProtectedRoute element={<BudgetForm/>} redirectTo="/login"/>}/>
                <Route path="/budget" element={<ProtectedRoute element={<BudgetListPage/>} redirectTo="/login"/>}/>
                <Route path="/login" element={<Login/>}/>
            </Routes>
        </BrowserRouter>
    );
};
