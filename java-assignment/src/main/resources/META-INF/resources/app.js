    angular.module("FulfilmentManagement", [])
      .controller("DashboardController", function($scope, $http, $q) {
        const API = {
          products: "/product",
          stores: "/store",
          warehouses: "/warehouse",
          fulfillment: "/fulfillment"
        };

        const pages = {"overview": "index.html", "locations": "locations.html", "warehouses": "warehouses.html", "products": "products.html", "stores": "stores.html", "fulfillment": "fulfillment.html", "help": "business-guide.html", "roadmap": "future-roadmap.html"};
        $scope.activeTab = document.body.dataset.tab || "overview";
        $scope.loading = false;
        $scope.notice = null;
        $scope.products = [];
        $scope.stores = [];
        $scope.warehouses = [];
        $scope.fulfillments = [];
        $scope.search = { products:"", stores:"", warehouses:"", fulfillments:"" };

        // Mirrors LocationGateway configuration; usage is calculated from the warehouse API.
        $scope.locationLimits = [
          { identification:"ZWOLLE-001", maxNumberOfWarehouses:1, maxCapacity:40 },
          { identification:"ZWOLLE-002", maxNumberOfWarehouses:2, maxCapacity:50 },
          { identification:"AMSTERDAM-001", maxNumberOfWarehouses:5, maxCapacity:100 },
          { identification:"AMSTERDAM-002", maxNumberOfWarehouses:3, maxCapacity:75 },
          { identification:"TILBURG-001", maxNumberOfWarehouses:1, maxCapacity:40 },
          { identification:"HELMOND-001", maxNumberOfWarehouses:1, maxCapacity:45 },
          { identification:"EINDHOVEN-001", maxNumberOfWarehouses:2, maxCapacity:70 },
          { identification:"VETSBY-001", maxNumberOfWarehouses:1, maxCapacity:90 }
        ];
        $scope.locations = $scope.locationLimits.map(l => l.identification);
        $scope.selectedLocation = "AMSTERDAM-001";
        $scope.segmentColors = ["#3157c8","#6495ed","#0e7490","#7c3aed","#0f766e"];
        $scope.locationWarehouses = l => $scope.warehouses.filter(w => w.location === l.identification);
        $scope.openLocation = l => {
          if ($scope.activeTab === "locations") {
            $scope.selectedLocation = l.identification;
            return;
          }
          window.location.assign(pages.locations + "?location=" + encodeURIComponent(l.identification));
        };
        $scope.createAtLocation = l => {
          window.location.assign(pages.warehouses + "?location=" + encodeURIComponent(l.identification));
        };
        $scope.locationDataReady = false;
        $scope.locationUsage = function(l) {
          const ws = $scope.warehouses.filter(w => w.location === l.identification);
          const capacity = ws.reduce((sum,w) => sum + Number(w.capacity || 0), 0);
          const stock = ws.reduce((sum,w) => sum + Number(w.stock || 0), 0);
          return { count:ws.length, capacity:capacity, stock:stock, remaining:l.maxCapacity-capacity, slots:l.maxNumberOfWarehouses-ws.length, percent:Math.round(100*capacity/l.maxCapacity), width:Math.min(100,Math.max(0,100*capacity/l.maxCapacity)), full:ws.length>=l.maxNumberOfWarehouses || capacity>=l.maxCapacity };
        };

        $scope.overviewCapacity = function() {
          const allocated = $scope.warehouses.reduce((sum,w) => sum + Number(w.capacity || 0), 0);
          const stock = $scope.warehouses.reduce((sum,w) => sum + Number(w.stock || 0), 0);
          const siteCapacity = $scope.locationLimits.reduce((sum,l) => sum + l.maxCapacity, 0);
          const usage = $scope.locationLimits.map($scope.locationUsage);
          const percent = (n,d) => d > 0 ? Math.max(0, Math.min(100, 100*n/d)) : 0;
          return { allocated, stock, siteCapacity, freeStorage:allocated-stock,
            unallocated:siteCapacity-allocated, allocationPercent:percent(allocated,siteCapacity),
            stockPercent:percent(stock,allocated), fullLocations:usage.filter(u=>u.full).length,
            availableSlots:usage.reduce((sum,u)=>sum+Math.max(0,u.slots),0) };
        };

        $scope.productForm = emptyProduct();
        $scope.storeForm = emptyStore();
        $scope.warehouseForm = emptyWarehouse();
        const initialLocation = new URLSearchParams(window.location.search).get("location");
        if ($scope.activeTab === "locations" && $scope.locations.includes(initialLocation)) {
          $scope.selectedLocation = initialLocation;
        }
        if ($scope.activeTab === "warehouses" && $scope.locations.includes(initialLocation)) {
          $scope.warehouseForm.location = initialLocation;
        }
        $scope.fulfillmentForm = emptyFulfillment();
        $scope.warehouseLookupId = "";
        $scope.warehouseLookupResult = null;
        $scope.replacementCode = "";
        $scope.replacementForm = emptyWarehouse();

        function emptyProduct() { return { id:null, name:"", description:"", price:null, stock:0 }; }
        function emptyStore() { return { id:null, name:"", quantityProductsInStock:0 }; }
        function emptyWarehouse() { return { id:null, businessUnitCode:"", location:"", capacity:0, stock:0 }; }
        function emptyFulfillment() { return { storeId:null, productId:null, warehouseBusinessUnitCode:"" }; }

        function request(config) {
          return $http(config).then(r => r.data, error => {
            const body = error.data || {};
            const message = body.error || body.message || error.statusText || "Request failed";
            return $q.reject({ status:error.status, message:message, body:body });
          });
        }

        function showError(error) {
          $scope.notice = { type:"error", text:(error && error.message) || String(error) };
        }
        function showSuccess(message) {
          $scope.notice = { type:"success", text:message };
        }
        function clearNotice() { $scope.notice = null; }

        function loadAll() {
          $scope.loading = true;
          $scope.locationDataReady = false;
          return $q.all([
            request({method:"GET", url:API.products}),
            request({method:"GET", url:API.stores}),
            request({method:"GET", url:API.warehouses}),
            request({method:"GET", url:API.fulfillment})
          ]).then(values => {
            $scope.products = values[0] || [];
            $scope.stores = values[1] || [];
            $scope.warehouses = values[2] || [];
            $scope.locationDataReady = true;
            $scope.fulfillments = values[3] || [];
          }).catch(showError).finally(() => { $scope.loading = false; });
        }

        $scope.refresh = function() { clearNotice(); return loadAll(); };
        $scope.setTab = function(tab) {
          if (tab === $scope.activeTab) { clearNotice(); return; }
          if (Object.prototype.hasOwnProperty.call(pages, tab)) window.location.assign(pages[tab]);
        };
        $scope.productName = id => { const p=$scope.products.find(x => x.id===id); return p ? p.name : "Product #"+id; };
        $scope.storeName = id => { const s=$scope.stores.find(x => x.id===id); return s ? s.name : "Store #"+id; };

        // PRODUCTS: POST /product, PUT /product/{id}, DELETE /product/{id}
        $scope.saveProduct = function() {
          const editing = !!$scope.productForm.id;
          const data = angular.copy($scope.productForm); delete data.id;
          request({method:editing?"PUT":"POST", url:editing?API.products+"/"+$scope.productForm.id:API.products, data:data})
            .then(() => { $scope.productForm=emptyProduct(); showSuccess(editing?"Product updated.":"Product created."); return loadAll(); })
            .catch(showError);
        };
        $scope.editProduct = p => { $scope.productForm=angular.copy(p); $scope.setTab("products"); };
        $scope.cancelProductEdit = () => { $scope.productForm=emptyProduct(); };
        $scope.deleteProduct = p => {
          if (!confirm("Delete product '"+p.name+"'?")) return;
          request({method:"DELETE", url:API.products+"/"+p.id})
            .then(() => { showSuccess("Product deleted."); return loadAll(); }).catch(showError);
        };

        // STORES: POST /store, PUT /store/{id}, DELETE /store/{id}
        $scope.saveStore = function() {
          const editing=!!$scope.storeForm.id;
          const data=angular.copy($scope.storeForm); delete data.id;
          request({method:editing?"PUT":"POST", url:editing?API.stores+"/"+$scope.storeForm.id:API.stores, data:data})
            .then(() => { $scope.storeForm=emptyStore(); showSuccess(editing?"Store updated.":"Store created."); return loadAll(); })
            .catch(showError);
        };
        $scope.editStore = s => { $scope.storeForm=angular.copy(s); $scope.setTab("stores"); };
        $scope.cancelStoreEdit = () => { $scope.storeForm=emptyStore(); };
        $scope.deleteStore = s => {
          if (!confirm("Delete store '"+s.name+"'?")) return;
          request({method:"DELETE", url:API.stores+"/"+s.id})
            .then(() => { showSuccess("Store deleted."); return loadAll(); }).catch(showError);
        };

        // WAREHOUSES: generated OpenAPI endpoints
        $scope.createWarehouse = function() {
          const data=angular.copy($scope.warehouseForm); delete data.id;
          request({method:"POST", url:API.warehouses, data:data})
            .then(() => { $scope.warehouseForm=emptyWarehouse(); showSuccess("Warehouse created."); return loadAll(); })
            .catch(showError);
        };
        $scope.archiveWarehouse = function(w) {
          if (!confirm("Archive warehouse "+w.businessUnitCode+"? The record will be retained as history.")) return;
          request({method:"DELETE", url:API.warehouses+"/"+encodeURIComponent(w.id)})
            .then(() => { showSuccess("Warehouse archived."); return loadAll(); }).catch(showError);
        };
        $scope.lookupWarehouse = function() {
          $scope.warehouseLookupResult=null;
          if (!$scope.warehouseLookupId) { showError({message:"Enter a warehouse ID first."}); return; }
          request({method:"GET", url:API.warehouses+"/"+encodeURIComponent($scope.warehouseLookupId)})
            .then(data => { $scope.warehouseLookupResult=data; clearNotice(); })
            .catch(showError);
        };
        $scope.prepareReplacement = function(w) {
          $scope.replacementCode=w.businessUnitCode;
          $scope.replacementForm={id:null,businessUnitCode:w.businessUnitCode,location:w.location,capacity:w.capacity,stock:w.stock};
          $scope.setTab("warehouses");
          document.getElementById("replacement-panel").scrollIntoView({behavior:"smooth",block:"start"});
        };
        $scope.replaceWarehouse = function() {
          if (!$scope.replacementCode) { showError({message:"Choose a warehouse to replace."}); return; }
          const data=angular.copy($scope.replacementForm); delete data.id;
          request({method:"POST", url:API.warehouses+"/"+encodeURIComponent($scope.replacementCode)+"/replacement", data:data})
            .then(() => { $scope.replacementCode=""; $scope.replacementForm=emptyWarehouse(); showSuccess("Warehouse replaced. The previous record is archived."); return loadAll(); })
            .catch(showError);
        };
        $scope.cancelReplacement = function() { $scope.replacementCode=""; $scope.replacementForm=emptyWarehouse(); };

        // FULFILLMENT: POST /fulfillment and DELETE /fulfillment/{id}
        $scope.createFulfillment = function() {
          const data=angular.copy($scope.fulfillmentForm);
          data.storeId=Number(data.storeId); data.productId=Number(data.productId);
          request({method:"POST", url:API.fulfillment, data:data})
            .then(() => { $scope.fulfillmentForm=emptyFulfillment(); showSuccess("Fulfillment association created."); return loadAll(); })
            .catch(showError);
        };
        $scope.deleteFulfillment = function(f) {
          if (!confirm("Remove this fulfillment association?")) return;
          request({method:"DELETE", url:API.fulfillment+"/"+f.id})
            .then(() => { showSuccess("Fulfillment association removed."); return loadAll(); }).catch(showError);
        };

        $scope.filtered = function(items, query, fields) {
          const q=(query||"").toLowerCase().trim();
          if (!q) return items || [];
          return (items||[]).filter(item => fields.some(field => String(item[field] == null ? "" : item[field]).toLowerCase().includes(q)));
        };
        $scope.trackById = item => item.id;
        loadAll();
      });
