
import { BrowserRouter, Route, Routes } from "react-router-dom";
import Adminroutes from "./routes/Adminroutes.jsx";
import AppRoutes from "./routes/Approutes.jsx";
import Vendorroutes from "./routes/Vendorroutes.jsx";

function App() {
  return (
    <BrowserRouter>
      <div className="app">
        <Routes>
          <Route path="/admin/*" element={<Adminroutes />} />
          <Route path="/vendor/*" element={<Vendorroutes />} />
          <Route path="/*" element={<AppRoutes />} />
        </Routes>
      </div>
    </BrowserRouter>
  );
}

export default App;
