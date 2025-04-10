import React, {useCallback, useEffect, useState} from "react";
import {Alert, Container, Spinner} from "react-bootstrap";
import {getRequest} from "./Auth";
import {Bar} from "react-chartjs-2";
import {BarElement, CategoryScale, Chart as ChartJS, Legend, LinearScale, Title, Tooltip} from "chart.js";

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

const ReportsChart = ({budgetType, categoryId, startDate, endDate}) => {
    const [reports, setReports] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const fetchReports = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const params = new URLSearchParams();
            params.append("budgetType", budgetType);
            if (categoryId) params.append("categoryId", categoryId);
            if (startDate) params.append("startDate", startDate);
            if (endDate) params.append("endDate", endDate);

            const response = await getRequest(`/api/report?${params.toString()}`, {params});

            if (response.status >= 200 && response.status < 300) {
                setReports(response.data);
            } else {
                throw new Error("Failed to fetch reports");
            }
        } catch (error) {
            setError("Error fetching data: " + error.message);
        } finally {
            setLoading(false);
        }
    }, [budgetType, categoryId, startDate, endDate]);

    useEffect(() => {
        fetchReports();
    }, [fetchReports]);

    const chartData = {
        labels: reports.map((_, index) => `Report ${index + 1}`),
        datasets: [
            {
                label: "Spent %",
                data: reports.map(report => report.spentPercent || 0),
                backgroundColor: "rgba(75, 192, 192, 0.8)",
                borderColor: "rgba(75, 192, 192, 1)",
                borderWidth: 1,
            },
            {
                label: "Remaining %",
                data: reports.map(report => report.remainingPercent || 0),
                backgroundColor: "rgba(255, 99, 132, 0.8)",
                borderColor: "rgba(255, 99, 132, 1)",
                borderWidth: 1,
            },
        ],
    };

    const options = {
        responsive: true,
        plugins: {
            title: {
                display: true,
                text: 'Spent vs Remaining Percentages',
            },
            legend: {
                position: 'top',
            },
        },
        scales: {
            x: {
                beginAtZero: true,
            },
            y: {
                beginAtZero: true,
                max: 100,
                stacked: true,
            },
        },
    };

    return (
        <Container className="mt-4">
            <h2>Reports</h2>
            {loading && <Spinner animation="border"/>}

            {error && <Alert variant="danger">{error}</Alert>}

            {!loading && !error && reports.length === 0 && (
                <Alert variant="info">No reports available</Alert>
            )}

            {!loading && !error && reports.length > 0 && (
                <div>
                    <Bar data={chartData} options={options}/>
                </div>
            )}
        </Container>
    );
};

export default ReportsChart;
