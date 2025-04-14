import React, {useEffect, useState} from "react";
import {Alert, Button, Card, Col, Container, Form, Row} from "react-bootstrap";
import "bootstrap/dist/css/bootstrap.min.css";
import CategoryItemModal from "./modal/CategoryItemModal";
import {useNavigate, useSearchParams} from "react-router-dom";
import {getUser, postRequest} from "./Auth";

export const BudgetForm = () => {
    const [estimateError, setEstimateError] = useState("");
    const [dateError, setDateError] = useState("");
    const [dateOption, setDateOption] = useState("month");
    const currentDate = new Date();
    const currentYear = currentDate.getFullYear();
    const currentMonth = (currentDate.getMonth() + 1).toString().padStart(2, "0");
    const [selectedYear, setSelectedYear] = useState(currentYear);
    const [selectedMonth, setSelectedMonth] = useState(currentMonth);
    const [selectedExpenseCategory, setSelectedExpenseCategory] = useState(null);
    const [selectedSavingCategory, setSelectedSavingCategory] = useState(null);
    const navigate = useNavigate();

    const [searchParams] = useSearchParams();
    const type = searchParams.get("type");
    const [budgetType, setBudgetType] = useState(type);

    const [budget, setBudget] = useState({
        description: "",
        authorEmail: "",
        category: null,
        budgetType: budgetType,
        estimate: "",
        startDate: "",
        endDate: "",
    });

    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
    };

    const handleChange = (e) => {
        const {name, value} = e.target;
        if (name === "budgetType") {
            setBudgetType(value);

            const newCategory = value === "expense" ? selectedExpenseCategory : selectedSavingCategory;

            setBudget({
                ...budget,
                budgetType: value,
                category: newCategory,
            });
        }

        if (name === "estimate") {
            const numericValue = parseFloat(value);
            if (numericValue <= 0) {
                setEstimateError("Estimate must be greater than 0.");
            } else if (numericValue > 99999999) {
                setEstimateError("Estimate cannot exceed 99,999,999.");
            } else {
                setEstimateError("");
            }
        } else if (name === "startDate" || name === "endDate") {
            if (name === "startDate" && budget.endDate && value > budget.endDate) {
                setDateError("Start date cannot be after end date.");
            } else if (name === "endDate" && budget.startDate && value < budget.startDate) {
                setDateError("End date cannot be before start date.");
            } else {
                setDateError("");
            }
        }
        setBudget({...budget, [name]: value});
    };

    const handleCategoryChange = (category) => {
        setBudget({...budget, category: category});
        if (budgetType === "expense") {
            setSelectedExpenseCategory(category);
        } else {
            setSelectedSavingCategory(category);
        }
    };

    const handleDateOptionChange = (e) => {
        const option = e.target.value;
        setDateOption(option);
        setBudget({...budget, startDate: "", endDate: ""});
        setDateError("");
        if (option === "month") {
            updateDatesFromYearAndMonth(selectedYear, selectedMonth);
        }
    };

    const updateDatesFromYearAndMonth = (year, month) => {
        if (!year || !month) return;
        const paddedMonth = month.toString().padStart(2, "0");
        const startDate = `${year}-${paddedMonth}-01`;
        const lastDay = new Date(year, parseInt(month, 10), 0).getDate();
        const endDate = `${year}-${paddedMonth}-${String(lastDay).padStart(2, "0")}`;
        setBudget((prev) => ({...prev, startDate, endDate}));
    };

    const handleYearChange = (e) => {
        const newYear = parseInt(e.target.value, 10);
        setSelectedYear(newYear);
        updateDatesFromYearAndMonth(newYear, selectedMonth);
    };

    const handleMonthChange = (e) => {
        const newMonth = e.target.value;
        setSelectedMonth(newMonth);
        updateDatesFromYearAndMonth(selectedYear, newMonth);
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        if (estimateError || dateError) {
            return;
        }

        if (!budget.category) {
            alert("Category is required.");
            return;
        }

        budget.authorEmail = await getUser();
        try {
            const response = await postRequest("/api/budget", budget);
            if (response.status === 201) {
                navigate(`/${type}`);
            }

        } catch (error) {
            console.error("Error creating budget", error);
            alert("Error creating budget.");
        }
    };

    useEffect(() => {
        const fetchUser = async () => {
            const userData = await getUser();
            setBudget((prevBudget) => ({
                ...prevBudget,
                author: userData,
            }));
        };
        fetchUser();
    }, []);


    useEffect(() => {
        if (dateOption === "month") {
            updateDatesFromYearAndMonth(selectedYear, selectedMonth);
        }
    }, [dateOption, selectedYear, selectedMonth]);

    const yearOptions = [];
    for (let y = currentYear - 5; y <= currentYear + 5; y++) {
        yearOptions.push(y);
    }

    const monthOptions = [];
    for (let m = 0; m < 12; m++) {
        const monthNumber = (m + 1).toString().padStart(2, "0");
        const label = new Date(0, m).toLocaleString("default", {month: "long"});
        monthOptions.push({value: monthNumber, label});
    }

    return (
        <Container className="mt-4">
            <Card className="shadow-sm p-4">
                <h2 className="text-center mb-4">Create Budget</h2>
                <Form.Group controlId="budgetType" className="mb-3">
                    <Form.Label column={"lg"}>Budget Type</Form.Label>
                    <div className="d-flex gap-3">
                        <Form.Check
                            type="radio"
                            label="Expense 💸"
                            name="budgetType"
                            value="expense"
                            checked={budgetType === "expense"}
                            onChange={handleChange}
                            className="radio-custom"
                        />
                        <Form.Check
                            type="radio"
                            label="Saving 💰"
                            name="budgetType"
                            value="saving"
                            checked={budgetType === "saving"}
                            onChange={handleChange}
                            className="radio-custom"
                        />
                    </div>
                </Form.Group>


                <Form onSubmit={handleSubmit}>

                    <Form.Group controlId="budgetCategory" className="mb-3">
                        <Form.Label column={"lg"}>Category</Form.Label>
                        <div className="d-flex gap-2">
                            <CategoryItemModal onCategorySelect={handleCategoryChange} budgetType={budgetType}/>
                        </div>
                        {budgetType === "expense" && selectedExpenseCategory && (
                            <Card
                                className="mt-3 p-2 text-center"
                                style={{
                                    backgroundColor: selectedExpenseCategory.color || "#f8f9fa",
                                    fontWeight: "bold",
                                }}
                            >
        <span className="fs-4 me-2">
            {convertToEmoji(selectedExpenseCategory.emojiUnicodeRepresentation)}
        </span>
                                {selectedExpenseCategory.name}
                            </Card>
                        )}

                        {budgetType === "saving" && selectedSavingCategory && (
                            <Card
                                className="mt-3 p-2 text-center"
                                style={{
                                    backgroundColor: selectedSavingCategory.color || "#f8f9fa",
                                    fontWeight: "bold",
                                }}
                            >
        <span className="fs-4 me-2">
            {convertToEmoji(selectedSavingCategory.emojiUnicodeRepresentation)}
        </span>
                                {selectedSavingCategory.name}
                            </Card>
                        )}

                    </Form.Group>

                    <Form.Group controlId="budgetEstimate" className="mb-3">
                        <Form.Label column={"lg"}>Estimate</Form.Label>
                        <Form.Control
                            type="number"
                            step="0.01"
                            name="estimate"
                            value={budget.estimate}
                            onChange={handleChange}
                            required
                        />
                        {estimateError && <Alert variant="danger" className="mt-2">{estimateError}</Alert>}
                    </Form.Group>
                    <Form.Group controlId="budgetDescription" className="mb-3">
                        <Form.Label column={"lg"}>Description</Form.Label>
                        <Form.Control
                            type="text"
                            name="description"
                            value={budget.description}
                            onChange={handleChange}
                        />
                    </Form.Group>
                    <Form.Group controlId="dateOption" className="mb-3">
                        <Form.Label column={"lg"}>Date Option</Form.Label>
                        <div>
                            <Form.Check
                                inline
                                label="Select Month"
                                type="radio"
                                name="dateOption"
                                value="month"
                                checked={dateOption === "month"}
                                onChange={handleDateOptionChange}
                            />
                            <Form.Check
                                inline
                                label="Exact Dates"
                                type="radio"
                                name="dateOption"
                                value="exact"
                                checked={dateOption === "exact"}
                                onChange={handleDateOptionChange}
                            />
                        </div>
                    </Form.Group>

                    {dateOption === "exact" ? (
                        <div className="d-flex gap-3">
                            <Form.Group controlId="budgetStartDate" className="mb-3 flex-fill">
                                <Form.Label column={"lg"}>Start Date</Form.Label>
                                <Form.Control
                                    type="date"
                                    name="startDate"
                                    value={budget.startDate}
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>

                            <Form.Group controlId="budgetEndDate" className="mb-3 flex-fill">
                                <Form.Label column={"lg"}>End Date</Form.Label>
                                <Form.Control
                                    type="date"
                                    name="endDate"
                                    value={budget.endDate}
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>

                        </div>
                    ) : (
                        <Row>
                            <Col md={9}>
                                <Form.Group controlId="budgetMonth" className="mb-3">
                                    <Form.Label column={"lg"}>Current Month</Form.Label>
                                    <Form.Control
                                        as="select"
                                        value={selectedMonth}
                                        onChange={handleMonthChange}
                                        required
                                    >
                                        {monthOptions.map((option) => (
                                            <option key={option.value} value={option.value}>
                                                {option.label}
                                            </option>
                                        ))}
                                    </Form.Control>
                                    <Form.Text className="text-muted">
                                        The start date will be set to the first day and the end date to the last day of
                                        the selected month.
                                    </Form.Text>
                                </Form.Group>
                            </Col>
                            <Col md={3}>
                                <Form.Group controlId="budgetYear" className="mb-3">
                                    <Form.Label column={"lg"}>Select Year</Form.Label>
                                    <Form.Control
                                        as="select"
                                        value={selectedYear}
                                        onChange={handleYearChange}
                                        required
                                    >
                                        {yearOptions.map((year) => (
                                            <option key={year} value={year}>
                                                {year}
                                            </option>
                                        ))}
                                    </Form.Control>
                                </Form.Group>
                            </Col>
                        </Row>
                    )}
                    {dateError && <Alert variant="danger" className="mt-2">{dateError}</Alert>}

                    <Button variant="success" type="submit" className="w-100 mt-3">
                        Create Budget
                    </Button>
                </Form>
            </Card>
        </Container>
    );
};

export default BudgetForm;
