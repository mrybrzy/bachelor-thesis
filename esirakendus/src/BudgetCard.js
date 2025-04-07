import React, {useState} from 'react';
import {Col, ProgressBar} from 'react-bootstrap';
import {formatDate} from './Auth';
import {ThreeDotsVertical} from "react-bootstrap-icons";
import TransactionCreationModal from './modal/TransactionCreationModal';
import UserBudgetAccessModal from './modal/UserBudgetAccessModal';

const BudgetCard = ({budget, cardRef, maxCardHeight, onModalClose}) => {
    const [showAddModal, setShowAddModal] = useState(false);
    const [selectedBudgetId, setSelectedBudgetId] = useState(null);
    const [showUserBudgetAccessModal, setShowUserBudgetAccessModal] = useState(false);

    const progressPercentage = Math.min((budget.total / budget.estimate) * 100, 100);
    const isOverBudget = budget.variance < 0;

    const handleCloseAddExpenseModal = () => {
        setShowAddModal(false);
        setSelectedBudgetId(null);
    };
    const handleOpenAddExpenseModal = (budgetId) => {
        setSelectedBudgetId(budgetId);
        setShowAddModal(true);
    };


    const handleOpenUserBudgetAccessModal = (budgetId) => {
        setSelectedBudgetId(budgetId);
        setShowUserBudgetAccessModal(true);
    };

    const handleCloseUserBudgetAccessModal = () => {
        setShowUserBudgetAccessModal(false);
    };

    return (
        <Col className="mb-4">
            <div
                ref={cardRef}
                className=" p-3 rounded shadow-sm position-relative"
                style={{
                    backgroundColor: budget.category.color,
                    height: `${maxCardHeight}px`,
                    cursor: 'pointer',
                }}
                onClick={() => handleOpenAddExpenseModal(budget.budgetId)}
            >
                <div className="d-flex justify-content-between align-items-center w-100">
                    <h5>{budget.category.name} {String.fromCodePoint(parseInt(budget.category.emojiUnicodeRepresentation, 16))}</h5>
                    <ThreeDotsVertical
                        size={40}
                        className="cursor-pointer p-2"
                        onClick={(e) => {
                            e.stopPropagation();
                            handleOpenUserBudgetAccessModal(budget.budgetId);
                        }}
                    />
                </div>

                {budget.description && <p><strong>Description:</strong> {budget.description}</p>}

                <p><strong></strong>{formatDate(budget.startDate)} - {formatDate(budget.endDate)}</p>

                <div className="w-100 mb-2 position-relative">
                    <ProgressBar
                        now={progressPercentage}
                        variant={isOverBudget ? "danger" : "success"}
                        className="h-2 rounded"
                    />
                    <div
                        className={`position-absolute top-50 start-50 translate-middle fw-bold ${isOverBudget ? 'text-white' : 'text-dark'}`}
                    >
                        {budget.total.toFixed(2)}€
                    </div>
                </div>

                <div className="text-center">
                    {isOverBudget ? (
                        <p className="text-danger fw-bold small">
                            <strong>Over:</strong> {Math.abs(budget.variance).toFixed(2)}€
                        </p>
                    ) : (
                        <p className="text-success fw-bold small">
                            <strong>To Go:</strong> {budget.variance.toFixed(2)}€
                        </p>
                    )}
                </div>

            </div>

            <TransactionCreationModal
                type={budget.budgetType}
                show={showAddModal}
                handleClose={handleCloseAddExpenseModal}
                selectedBudgetId={selectedBudgetId}
                onModalClose={onModalClose}
            />

            <UserBudgetAccessModal
                show={showUserBudgetAccessModal}
                handleClose={handleCloseUserBudgetAccessModal}
                selectedBudgetId={selectedBudgetId}
            />
        </Col>

    );
};

export default BudgetCard;
