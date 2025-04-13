import React, {useCallback, useEffect, useState} from "react";
import SearchBar from "./SearchBar";
import {Alert, Col, Container, Row, Spinner} from "react-bootstrap";
import {getRequest} from "./Auth";
import PieChart from "./chart/PieChart";
import DoubleBarChart from "./chart/DoubleBarChart";

export const Home = () => {
    const [viewType, setViewType] = useState("expense");
    const [startDate] = useState(() => {
        const date = new Date();
        date.setDate(1);
        return date.toISOString().split("T")[0];
    });
    const [endDate] = useState(() => {
        const date = new Date();
        date.setMonth(date.getMonth() + 1);
        date.setDate(0);
        return date.toISOString().split("T")[0];
    });
    const [doubleBarChartDataExpense, setDoubleBarChartDataExpense] = useState([]);
    const [doubleBarChartDataSaving, setDoubleBarChartDataSaving] = useState([]);
    const [pieChartDataExpense, setPieChartDataExpense] = useState([]);
    const [pieChartDataSaving, setPieChartDataSaving] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [searchParams, setSearchParams] = useState({
        categoryId: "",
        startDate,
        endDate,
    });

    const fetchBudgets = useCallback(async () => {
        setLoading(true);
        try {
            const {startDate, endDate} = searchParams;

            const fetchPieChartData = async (budgetType) => {
                const url = `/api/report/pie-chart/${budgetType}/${startDate}/${endDate}`;
                const response = await getRequest(url);
                return response.status === 200 ? response.data : [];
            };

            const fetchDoubleBarChartData = async (budgetType) => {
                const url = `/api/report/double-bar-chart/${budgetType}/${startDate}/${endDate}`;
                const response = await getRequest(url);
                return response.status === 200 ? response.data : [];
            };

            const [
                expensePie, savingPie,
                expenseBar, savingBar
            ] = await Promise.all([
                fetchPieChartData("expense"),
                fetchPieChartData("saving"),
                fetchDoubleBarChartData("expense"),
                fetchDoubleBarChartData("saving"),
            ]);

            setPieChartDataExpense(expensePie);
            setPieChartDataSaving(savingPie);
            setDoubleBarChartDataExpense(expenseBar);
            setDoubleBarChartDataSaving(savingBar);

        } catch (error) {
            console.error("Error fetching data:", error);
            setError("Error fetching budgets. Please try again later.");
        } finally {
            setLoading(false);
        }
    }, [searchParams]);


    useEffect(() => {
        fetchBudgets();
    }, [fetchBudgets, searchParams]);


    const handleSearchParamsChange = (newParams) => {
        setSearchParams(newParams);
    };

    if (loading) {
        return (
            <Container className="d-flex justify-content-center">
                <Spinner animation="border" variant="primary"/>
            </Container>
        );
    }

    if (error) {
        return <Alert variant="danger">{error}</Alert>;
    }

    return (
        <Container>
            <SearchBar onSearch={handleSearchParamsChange} currentParams={searchParams} dates={true}/>

            <Row className="justify-content-center my-3">
                <Col md="auto">
                    <div className="d-flex gap-2">
                        <button
                            className={`btn ${viewType === "expense" ? "btn-primary" : "btn-outline-primary"}`}
                            onClick={() => setViewType("expense")}
                        >
                            Expense
                        </button>
                        <button
                            className={`btn ${viewType === "saving" ? "btn-success" : "btn-outline-success"}`}
                            onClick={() => setViewType("saving")}
                        >
                            Saving
                        </button>
                    </div>
                </Col>
            </Row>
            <Row className="justify-content-center mt-4">
                <Col md={6} className="d-flex flex-column align-items-center">
                    <h2 className="text-center">
                        {viewType === "expense" ? "Expenses" : "Savings"}
                    </h2>
                    <PieChart
                        pieChartData={
                            viewType === "expense"
                                ? pieChartDataExpense
                                : pieChartDataSaving
                        }
                    />
                </Col>
            </Row>
            <DoubleBarChart budgetData={
                viewType === "expense"
                    ? doubleBarChartDataExpense
                    : doubleBarChartDataSaving
            }/>
        </Container>
    );

};
