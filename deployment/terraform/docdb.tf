# DocumentDB Subnet Group
resource "aws_docdb_subnet_group" "this" {
  name       = "${var.project_name}-docdb-subnet-group"
  subnet_ids = [for s in aws_subnet.private : s.id]
  tags       = { Project = var.project_name }
}

# DocumentDB Cluster
resource "aws_docdb_cluster" "this" {
  cluster_identifier      = "${var.project_name}-docdb"
  master_username         = var.docdb_username
  master_password         = var.docdb_password
  db_subnet_group_name    = aws_docdb_subnet_group.this.name
  vpc_security_group_ids  = [aws_security_group.docdb.id]
  backup_retention_period = 1
  deletion_protection     = false
  tags                    = { Project = var.project_name }
}

# DocumentDB Instance
resource "aws_docdb_cluster_instance" "this" {
  identifier         = "${var.project_name}-docdb-1"
  cluster_identifier = aws_docdb_cluster.this.id
  instance_class     = var.docdb_instance_class
  tags               = { Project = var.project_name }
}

output "docdb_endpoint" {
  description = "DocumentDB cluster endpoint"
  value       = aws_docdb_cluster.this.endpoint
}
