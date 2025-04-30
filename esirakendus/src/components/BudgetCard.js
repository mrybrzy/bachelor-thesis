import React, {useState} from "react";
import {Button, Col, ProgressBar} from "react-bootstrap";
import {formatDate} from "../authentication/Auth";
import {PeopleFill, PersonPlusFill} from "react-bootstrap-icons";
import TransactionCreationModal from "../modal/TransactionCreationModal";
import UserBudgetAccessModal from "../modal/UserBudgetAccessModal";
import i18n from "../i18n";
import {useTranslation} from "react-i18next";

const BudgetCard = ({budget, cardRef, maxCardHeight, onModalClose}) => {
    const [showAddModal, setShowAddModal] = useState(false);
    const [selectedBudget, setSelectedBudget] = useState(null);
    const [showUserBudgetAccessModal, setShowUserBudgetAccessModal] = useState(false);
    const {t, ready} = useTranslation();
    if (!ready) return null;

    const progressPercentage = budget.estimate
        ? Math.min((budget.total / budget.estimate) * 100, 100)
        : 0;
    const isOverBudget = budget.variance < 0;

    const handleCloseAddTransactionModal = () => {
        setShowAddModal(false);
        setSelectedBudget(null);
    };

    const handleOpenAddTransactionModal = (budgetId) => {
        setSelectedBudget(budgetId);
        setShowAddModal(true);
    };

    const handleOpenUserBudgetAccessModal = (budgetId) => {
        setSelectedBudget(budgetId);
        setShowUserBudgetAccessModal(true);
    };

    const handleCloseUserBudgetAccessModal = () => {
        setShowUserBudgetAccessModal(false);
    };

    return (
        <Col className="mb-4">
            <div
                ref={cardRef}
                className="p-3 rounded shadow-sm position-relative text-dark w-100"
                style={{
                    backgroundColor: budget.category.color,
                    minHeight: "200px",
                    maxHeight: `${maxCardHeight}px`,
                    cursor: "pointer",
                    borderRadius: "3px",
                    display: "flex",
                    flexDirection: "column",
                    justifyContent: "space-between",
                }}
                onClick={() => handleOpenAddTransactionModal(budget)}
            >
                <div className="d-flex justify-content-between align-items-center w-100">
                    <h5 className="text-truncate d-flex align-items-center">
                        {t(`category.${budget.category.categoryId}`, {defaultValue: budget.category.name})} {String.fromCodePoint(parseInt(budget.category.emojiUnicodeRepresentation, 16))}
                    </h5>
                    <Button
                        variant="link"
                        className="p-0"
                        onClick={(e) => {
                            e.stopPropagation();
                            handleOpenUserBudgetAccessModal(budget);
                        }}
                    >
                        {budget.shared ? (
                            <PeopleFill size={25} className="ms-2 text-dark-emphasis"/>
                        ) : (
                            <PersonPlusFill size={25} className="ms-2 text-dark-emphasis"/>
                        )}
                    </Button>
                </div>

                {budget.description && (
                    <p className="text-truncate">
                        <strong>{t(`budget.description`)}</strong> {budget.description}
                    </p>
                )}

                <p className="small text-muted">
                    {formatDate(budget.startDate, i18n.language)} - {formatDate(budget.endDate, i18n.language)}
                </p>

                <div className="w-100 mb-2 position-relative">
                    <ProgressBar
                        now={progressPercentage}
                        variant="light"
                        style={{height: "10px", background: "rgba(0,0,0,0.18)"}}
                    />
                    <div className={`position-absolute top-50 start-50 translate-middle fw-bold text-dark`}>
                        {budget.total.toFixed(2)}€
                    </div>
                </div>

                <div className="text-center p-2 w-100"
                     style={{background: "rgba(0,0,0,0.1)", borderRadius: "0 0 3px 3px"}}>
                    {isOverBudget ? (
                        <p className="fw-bold small mb-0">
                            {Math.abs(budget.variance).toFixed(2)}€ <strong>{t(`budget.over`)}</strong>
                        </p>
                    ) : (
                        <p className="fw-bold small mb-0">
                            {budget.variance.toFixed(2)}€ <strong>{t(`budget.under.${budget.budgetType}`)}</strong>
                        </p>
                    )}
                </div>
            </div>

            <TransactionCreationModal
                type={budget.budgetType}
                show={showAddModal}
                handleClose={handleCloseAddTransactionModal}
                selectedBudget={selectedBudget}
                onModalClose={onModalClose}
            />

            <UserBudgetAccessModal
                show={showUserBudgetAccessModal}
                handleClose={handleCloseUserBudgetAccessModal}
                selectedBudget={selectedBudget}
                onModalClose={onModalClose}
            />
        </Col>
    );
};

export default BudgetCard;
