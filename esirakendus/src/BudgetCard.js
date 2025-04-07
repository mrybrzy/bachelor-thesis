import React from 'react';
import {Col, ProgressBar} from 'react-bootstrap';
import {formatDate} from './Auth';

const BudgetCard = ({budget, onClick, cardRef, maxCardHeight}) => {
    const progressPercentage = Math.min((budget.total / budget.estimate) * 100, 100);
    const isOverBudget = budget.variance < 0;

    return (
        <Col key={budget.budgetId} xs={12} sm={4} md={6} lg={3} className="mb-4">
            <div
                ref={cardRef}
                style={{
                    backgroundColor: budget.category.color,
                    padding: '15px',
                    borderRadius: '8px',
                    boxShadow: '0 2px 10px rgba(0, 0, 0, 0.1)',
                    cursor: 'pointer',
                    position: 'relative',
                    height: `${maxCardHeight}px`,
                }}
                className="d-flex flex-column align-items-start justify-content-center"
                onClick={() => onClick(budget.budgetId)}
            >
                <h5>{budget.category.name} {String.fromCodePoint(parseInt(budget.category.emojiUnicodeRepresentation, 16))}</h5>
                {budget.description && <p><strong>Description :</strong> {budget.description}</p>}
                <p>{budget.budgetType}</p>
                <p><strong></strong>{formatDate(budget.startDate)} - {formatDate(budget.endDate)}</p>

                <div style={{width: '100%', marginBottom: '10px', position: 'relative'}}>
                    <ProgressBar
                        now={progressPercentage}
                        variant={isOverBudget ? "danger" : "success"}
                        style={{height: '20px', borderRadius: '5px'}}
                    />
                    <div
                        style={{
                            position: 'absolute',
                            top: '50%',
                            left: '50%',
                            transform: 'translate(-50%, -50%)',
                            fontWeight: 'bold',
                            color: isOverBudget ? 'white' : 'black'
                        }}
                    >
                        {budget.total.toFixed(2)}€
                    </div>
                </div>

                <div style={{textAlign: 'center'}}>
                    {isOverBudget ? (
                        <p style={{color: 'red', fontWeight: 'bold'}}>
                            <strong>Over:</strong> {Math.abs(budget.variance).toFixed(2)}€
                        </p>
                    ) : (
                        <p style={{color: 'green', fontWeight: 'bold'}}>
                            <strong>To Go:</strong> {budget.variance.toFixed(2)}€
                        </p>
                    )}
                </div>
            </div>
        </Col>
    );
};

export default BudgetCard;
