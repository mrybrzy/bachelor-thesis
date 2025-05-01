import React, {useEffect, useState} from "react";
import {Button, Card, Col, Container, Form, Row, ToggleButton, ToggleButtonGroup} from "react-bootstrap";
import "bootstrap/dist/css/bootstrap.min.css";
import CategoryItemModal from "../modal/CategoryItemModal";
import {useNavigate, useSearchParams} from "react-router-dom";
import {getUser, postRequest} from "../authentication/Auth";
import {useTranslation} from "react-i18next";
import i18n from "../i18n";
import {toast, Toaster} from "react-hot-toast";

export const BudgetForm = () => {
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
    const {t, ready} = useTranslation();
    const [repeatCount, setRepeatCount] = useState(1);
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
            setBudget({...budget, budgetType: value, category: newCategory});
        } else {
            setBudget({...budget, [name]: value});
        }
    };

    const handleCategoryChange = (category) => {
        setBudget({...budget, category: category});
        if (budgetType === "expense") {
            setSelectedExpenseCategory(category);
        } else {
            setSelectedSavingCategory(category);
        }
    };

    const handleDateOptionChange = (value) => {
        setDateOption(value);
        setBudget({...budget, startDate: "", endDate: ""});
        if (value === "month") {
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
        const authorEmail = await getUser();

        for (let i = 0; i < repeatCount; i++) {
            const start = new Date(budget.startDate);
            start.setMonth(start.getMonth() + i);

            const paddedMonth = String(start.getMonth() + 1).padStart(2, '0');
            const startDate = `${start.getFullYear()}-${paddedMonth}-01`;
            const lastDay = new Date(start.getFullYear(), start.getMonth() + 1, 0).getDate();
            const endDate = `${start.getFullYear()}-${paddedMonth}-${String(lastDay).padStart(2, "0")}`;

            const repeatedBudget = {
                ...budget,
                authorEmail,
                startDate,
                endDate
            };

            const response = await postRequest("/api/budget", repeatedBudget);
            if (response.status !== 201) {
                toast.error(`Failed for ${startDate}`);
                return;
            }
        }

        toast.success("Budget(s) created successfully!");
        navigate(`/${budgetType}`);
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

    if (!ready) return null;

    const yearOptions = [];
    for (let y = currentYear - 5; y <= currentYear + 5; y++) {
        yearOptions.push(y);
    }

    const monthOptions = [];
    for (let m = 0; m < 12; m++) {
        const monthNumber = (m + 1).toString().padStart(2, "0");
        const label = new Date(0, m).toLocaleString(i18n.language, {month: "long"});
        const capitalizedLabel = label.charAt(0).toUpperCase() + label.slice(1);
        monthOptions.push({value: monthNumber, label: capitalizedLabel});
    }

    return (
        <Container className="mt-2" style={{maxWidth: "600px", overflow: "hidden"}}>
            <Toaster position="top-center" reverseOrder={false}/>
            <Card className="shadow-sm p-3">
                <h2 className="text-center mb-3">{t('budget.createBudget')}</h2>

                <Form onSubmit={handleSubmit} className="compact-form">
                    <Form.Group controlId="budgetType" className="mb-2">
                        <Form.Label column="lg">{t('budget.budgetType')}</Form.Label>
                        <div className="d-flex gap-2 mb-2">
                            <ToggleButton
                                id="budget-radio-expense"
                                type="radio"
                                variant={budgetType === "expense" ? "success" : "outline-success"}
                                name="budgetType"
                                value="expense"
                                checked={budgetType === "expense"}
                                onChange={() =>
                                    handleChange({target: {name: "budgetType", value: "expense"}})
                                }
                                className="fs-6 px-2 py-1 flex-fill"
                            >
                                {t('budget.expenseLabel')}
                            </ToggleButton>
                            <ToggleButton
                                id="budget-radio-saving"
                                type="radio"
                                variant={budgetType === "saving" ? "success" : "outline-success"}
                                name="budgetType"
                                value="saving"
                                checked={budgetType === "saving"}
                                onChange={() =>
                                    handleChange({target: {name: "budgetType", value: "saving"}})
                                }
                                className="fs-6 px-2 py-1 flex-fill"
                            >
                                {t('budget.savingLabel')}
                            </ToggleButton>
                        </div>
                    </Form.Group>

                    <Form.Group controlId="budgetCategory" className="mb-2">
                        <Form.Label column="lg">{t('category.category')}</Form.Label>
                        <div className="d-flex gap-2">
                            <CategoryItemModal onCategorySelect={handleCategoryChange} budgetType={budgetType}/>
                        </div>

                        {budgetType === "expense" && selectedExpenseCategory && (
                            <Card className="mt-2 p-2 text-center" style={{
                                backgroundColor: selectedExpenseCategory.color || "#f8f9fa",
                                fontWeight: "bold"
                            }}>
                                <div className="d-flex align-items-center justify-content-center">
                                <span className="fs-5 me-2">
                                    {convertToEmoji(selectedExpenseCategory.emojiUnicodeRepresentation)}
                                </span>
                                    {t(`category.${selectedExpenseCategory.categoryId}`, {
                                        defaultValue: selectedExpenseCategory.name
                                    })}
                                </div>
                            </Card>
                        )}

                        {budgetType === "saving" && selectedSavingCategory && (
                            <Card className="mt-2 p-2 text-center" style={{
                                backgroundColor: selectedSavingCategory.color || "#f8f9fa",
                                fontWeight: "bold"
                            }}>
                                <div className="d-flex align-items-center justify-content-center">
                                <span className="fs-5 me-2">
                                    {convertToEmoji(selectedSavingCategory.emojiUnicodeRepresentation)}
                                </span>
                                    {t(`category.${selectedSavingCategory.categoryId}`, {
                                        defaultValue: selectedSavingCategory.name
                                    })}
                                </div>
                            </Card>
                        )}

                    </Form.Group>

                    <Form.Group controlId="budgetEstimate" className="mb-2">
                        <Form.Label column="lg">{t('budget.amount')} €</Form.Label>
                        <Form.Control
                            type="number"
                            step="0.01"
                            name="estimate"
                            value={budget.estimate}
                            onChange={handleChange}
                            required
                        />
                    </Form.Group>

                    <Form.Group controlId="budgetDescription" className="mb-2">
                        <Form.Label column="lg">{t('budget.descriptionForm')}</Form.Label>
                        <Form.Control
                            type="text"
                            name="description"
                            value={budget.description}
                            onChange={handleChange}
                        />
                    </Form.Group>

                    <Form.Group controlId="dateOption" className="mb-2">
                        <Form.Label column="lg">{t('date.dateOption')}</Form.Label>
                        <ToggleButtonGroup
                            type="radio"
                            name="dateOption"
                            value={dateOption}
                            onChange={handleDateOptionChange}
                            className="w-100 mb-2"
                        >
                            <ToggleButton
                                id="radio-month"
                                value="month"
                                variant={dateOption === "month" ? "success" : "outline-success"}
                                className="flex-fill"
                            >
                                {t('date.selectMonth')}
                            </ToggleButton>
                            <ToggleButton
                                id="radio-exact"
                                value="exact"
                                variant={dateOption === "exact" ? "success" : "outline-success"}
                                className="flex-fill"
                            >
                                {t('date.exactDates')}
                            </ToggleButton>
                        </ToggleButtonGroup>
                    </Form.Group>

                    {dateOption === "exact" ? (
                        <div className="d-flex gap-2">
                            <Form.Group controlId="budgetStartDate" className="mb-2 flex-fill">
                                <Form.Label column="lg">{t('date.startDate')}</Form.Label>
                                <Form.Control
                                    type="date"
                                    name="startDate"
                                    value={budget.startDate}
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>

                            <Form.Group controlId="budgetEndDate" className="mb-2 flex-fill">
                                <Form.Label column="lg">{t('date.endDate')}</Form.Label>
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
                        <>
                            <Row>
                                <Col md={8}>
                                    <Form.Group controlId="budgetMonth" className="mb-2">
                                        <Form.Label column="lg">{t('date.currentMonth')}</Form.Label>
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
                                    </Form.Group>
                                </Col>

                                <Col md={4}>
                                    <Form.Group controlId="budgetYear" className="mb-2">
                                        <Form.Label column="lg">{t('date.selectYear')}</Form.Label>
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
                            <Form.Text className="text-muted">{t('date.startEndMonthText')}</Form.Text>


                            <Row className="mb-3">
                                <Col md={3}>
                                    <Form.Group controlId="repeatCount" className="mb-0">
                                        <Form.Label column="lg">
                                            {t('budget.repeatHowManyMonths') || "Repeat months"}
                                        </Form.Label>
                                        <Form.Control
                                            type="number"
                                            min={1}
                                            max={12}
                                            value={repeatCount}
                                            onChange={(e) => {
                                                const val = e.target.value;
                                                setRepeatCount(val === "" ? "" : val);
                                            }}
                                            onBlur={(e) => {
                                                let val = parseInt(e.target.value, 10);
                                                if (isNaN(val)) val = 1;
                                                val = Math.min(12, Math.max(1, val));
                                                setRepeatCount(val);
                                            }}
                                        />
                                    </Form.Group>
                                </Col>
                                <Col md={9} className="pt-4 ps-2">
                                    <small className="text-muted">
                                        {t('budget.repeatHowManyMonthsDescription') ||
                                            "Number of months this budget should repeat after the selected month."}
                                    </small>
                                </Col>
                            </Row>


                        </>
                    )}

                    <Button variant="success" type="submit" className="w-100 mt-3">
                        {t('budget.createBudget')}
                    </Button>
                </Form>
            </Card>

        </Container>
    );
};

export default BudgetForm;
