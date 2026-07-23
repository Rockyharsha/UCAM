@echo off
echo.
echo  ===============================================================
echo   Mock SAP Service - Ascent Circuits MES Integration Testing
echo  ===============================================================
echo.

:: Install dependencies
pip install -r requirements.txt

echo.
echo  Starting Mock SAP on http://localhost:5055
echo  API Key: mock-sap-dev-key
echo.
echo  Open index.html in your browser for the dashboard.
echo.

python app.py
